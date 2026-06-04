package com.calendar.cn.core.service;

import com.calendar.cn.common.constant.HolidayConstants;
import com.calendar.cn.common.model.DayResult;
import com.calendar.cn.common.model.HolidayDay;
import com.calendar.cn.common.model.PaperUrl;
import com.calendar.cn.common.model.Rule;
import com.calendar.cn.infrastructure.repository.FetchLogRepository;
import com.calendar.cn.infrastructure.repository.HolidayDayRepository;
import com.calendar.cn.infrastructure.repository.HolidayYearRepository;
import com.calendar.cn.infrastructure.repository.PaperUrlRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

/**
 * 节假日抓取编排服务
 * 对应 Python: fetch_holiday + update_data
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class HolidayFetchService {

    private final GovSearchService govSearchService;
    private final PaperFetchService paperFetchService;
    private final RuleExtractService ruleExtractService;
    private final HolidayYearRepository holidayYearRepository;
    private final HolidayDayRepository holidayDayRepository;
    private final PaperUrlRepository paperUrlRepository;
    private final FetchLogRepository fetchLogRepository;

    /**
     * 抓取并保存指定年份的节假日数据
     * 对应 Python: fetch_holiday
     */
    @Transactional
    public void fetchAndSaveHoliday(int year) {
        long startTime = System.currentTimeMillis();
        log.info("Start fetching holiday data for year: {}", year);

        try {
            // 1. 获取公文URL列表
            List<String> paperUrls = govSearchService.getFilteredPaperUrls(year);
            log.info("Found {} paper URLs for year {}", paperUrls.size(), year);
            fetchLogRepository.log(year, null, "SEARCH", "SUCCESS",
                    "Found " + paperUrls.size() + " papers",
                    (int) (System.currentTimeMillis() - startTime));

            // 2. 解析每个公文，收集天数（用 TreeMap 按日期排序，后写入覆盖先写入）
            Map<LocalDate, HolidayDay> daysMap = new TreeMap<>();

            for (String url : paperUrls) {
                try {
                    // 检查是否有预解析数据
                    if (HolidayConstants.PRE_PARSED_PAPERS.containsKey(url)) {
                        log.info("Using pre-parsed data for: {}", url);
                        List<DayResult> preParsed = HolidayConstants.PRE_PARSED_PAPERS.get(url);
                        for (DayResult dr : preParsed) {
                            HolidayDay day = new HolidayDay();
                            day.setYear(dr.getDate().getYear());
                            day.setHolidayName(""); // 预解析数据没有名称，由调用方设置
                            day.setHolidayDate(dr.getDate());
                            day.setIsOffDay(dr.isOffDay());
                            day.setSourceUrl(url);
                            daysMap.put(dr.getDate(), day);
                        }
                        continue;
                    }

                    // 3. 爬取公文内容
                    long fetchStart = System.currentTimeMillis();
                    String paperContent = paperFetchService.fetchPaperContent(url);
                    fetchLogRepository.log(year, url, "FETCH", "SUCCESS", null,
                            (int) (System.currentTimeMillis() - fetchStart));

                    // 4. 提取规则
                    long ruleStart = System.currentTimeMillis();
                    List<Rule> rules = ruleExtractService.extractRules(paperContent);
                    fetchLogRepository.log(year, url, "PARSE", "SUCCESS",
                            "Extracted " + rules.size() + " rules",
                            (int) (System.currentTimeMillis() - ruleStart));

                    // 5. 解析每个规则的描述
                    for (Rule rule : rules) {
                        try {
                            DescriptionParseService parser = new DescriptionParseService(
                                    rule.getDescription(), year);
                            List<DayResult> dayResults = parser.parse();

                            for (DayResult dr : dayResults) {
                                HolidayDay day = new HolidayDay();
                                day.setYear(dr.getDate().getYear());
                                day.setHolidayName(rule.getName());
                                day.setHolidayDate(dr.getDate());
                                day.setIsOffDay(dr.isOffDay());
                                day.setSourceUrl(url);
                                daysMap.put(dr.getDate(), day); // 后写入覆盖先写入
                            }
                        } catch (Exception e) {
                            log.error("Failed to parse rule: {} - {}", rule.getName(), rule.getDescription(), e);
                            fetchLogRepository.log(year, url, "PARSE", "FAILED",
                                    "Rule: " + rule.getName() + ", Error: " + e.getMessage(), null);
                        }
                    }
                } catch (Exception e) {
                    log.error("Failed to process paper: {}", url, e);
                    fetchLogRepository.log(year, url, "FETCH", "FAILED", e.getMessage(), null);
                }
            }

            // 6. 保存到数据库
            if (!daysMap.isEmpty()) {
                saveToDatabase(year, paperUrls, new ArrayList<>(daysMap.values()));
            }

            // 7. 标记成功
            holidayYearRepository.markSuccess(year);
            fetchLogRepository.log(year, null, "SAVE", "SUCCESS",
                    "Saved " + daysMap.size() + " days",
                    (int) (System.currentTimeMillis() - startTime));

            log.info("Successfully fetched holiday data for year {}: {} days", year, daysMap.size());

        } catch (Exception e) {
            log.error("Failed to fetch holiday data for year {}", year, e);
            holidayYearRepository.markFailed(year, e.getMessage());
            fetchLogRepository.log(year, null, "SAVE", "FAILED", e.getMessage(),
                    (int) (System.currentTimeMillis() - startTime));
        }
    }

    /**
     * 抓取当年和明年的数据
     * 对应 Python: update_data (默认模式)
     */
    public void fetchCurrentAndNextYear() {
        int currentYear = LocalDate.now().getYear();
        for (int year = currentYear; year <= currentYear + 1; year++) {
            // 幂等性检查：今天已经成功抓取过则跳过
            if (isAlreadyFetchedToday(year)) {
                log.info("Year {} already fetched today, skipping", year);
                continue;
            }
            fetchAndSaveHoliday(year);
        }
    }

    /**
     * 抓取所有年份的数据（2007至今）
     * 对应 Python: update_data --all
     */
    public void fetchAllYears() {
        int currentYear = LocalDate.now().getYear();
        for (int year = 2007; year <= currentYear + 1; year++) {
            if (isAlreadyFetchedToday(year)) {
                log.info("Year {} already fetched today, skipping", year);
                continue;
            }
            fetchAndSaveHoliday(year);
        }
    }

    /**
     * 保存数据到数据库
     */
    private void saveToDatabase(int year, List<String> paperUrls, List<HolidayDay> days) {
        // 删除旧数据
        holidayDayRepository.deleteByYear(year);
        paperUrlRepository.deleteByYear(year);

        // 插入新数据
        holidayDayRepository.batchInsert(days);

        // 保存公文URL
        for (String url : paperUrls) {
            PaperUrl paperUrl = new PaperUrl();
            paperUrl.setYear(year);
            paperUrl.setUrl(url);
            paperUrl.setIsPreParsed(HolidayConstants.PRE_PARSED_PAPERS.containsKey(url));
            paperUrlRepository.save(paperUrl);
        }

        log.info("Saved {} days and {} paper URLs for year {}", days.size(), paperUrls.size(), year);
    }

    /**
     * 幂等性检查：今天是否已成功抓取
     */
    private boolean isAlreadyFetchedToday(int year) {
        com.calendar.cn.common.model.HolidayYear holidayYear = holidayYearRepository.getByYear(year);
        if (holidayYear == null || !"SUCCESS".equals(holidayYear.getFetchStatus())) {
            return false;
        }
        LocalDateTime fetchTime = holidayYear.getFetchTime();
        if (fetchTime == null) {
            return false;
        }
        return fetchTime.toLocalDate().equals(LocalDate.now());
    }
}
