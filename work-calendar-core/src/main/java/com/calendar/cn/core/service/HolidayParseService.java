package com.calendar.cn.core.service;

import com.calendar.cn.common.constant.HolidayConstants;
import com.calendar.cn.common.dto.ParseResponse;
import com.calendar.cn.common.model.DayResult;
import com.calendar.cn.common.model.HolidayDay;
import com.calendar.cn.common.model.PaperUrl;
import com.calendar.cn.common.model.Rule;
import com.calendar.cn.infrastructure.repository.FetchLogRepository;
import com.calendar.cn.infrastructure.repository.HolidayDayRepository;
import com.calendar.cn.infrastructure.repository.PaperUrlRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 假期解析服务（单个URL）
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class HolidayParseService {

    private final PaperFetchService paperFetchService;
    private final RuleExtractService ruleExtractService;
    private final HolidayDayRepository holidayDayRepository;
    private final PaperUrlRepository paperUrlRepository;
    private final FetchLogRepository fetchLogRepository;

    /**
     * 解析并保存单个公文URL的假期数据
     */
    @Transactional
    public ParseResponse parseAndSave(String url, int year) {
        long startTime = System.currentTimeMillis();
        log.info("Start parsing holiday from URL: {} for year: {}", url, year);

        try {
            // 1. 解析公文获取假期数据
            Map<LocalDate, HolidayDay> daysMap = parsePaper(url, year);

            if (daysMap.isEmpty()) {
                log.warn("No holiday data parsed from URL: {}", url);
                return ParseResponse.builder()
                        .status("SUCCESS")
                        .message("未解析到假期数据")
                        .dayCount(0)
                        .days(Collections.emptyList())
                        .build();
            }

            // 2. 保存到数据库
            List<HolidayDay> days = new ArrayList<>(daysMap.values());
            saveToDatabase(year, url, days);

            // 3. 记录成功日志
            fetchLogRepository.log(year, url, "SAVE", "SUCCESS",
                    "Saved " + days.size() + " days",
                    (int) (System.currentTimeMillis() - startTime));

            log.info("Successfully parsed and saved {} days from URL: {}", days.size(), url);

            // 4. 构建响应
            return ParseResponse.builder()
                    .status("SUCCESS")
                    .message("解析成功")
                    .dayCount(days.size())
                    .days(days.stream()
                            .map(day -> ParseResponse.DayInfo.builder()
                                    .holidayName(day.getHolidayName())
                                    .holidayDate(day.getHolidayDate())
                                    .isOffDay(day.getIsOffDay())
                                    .build())
                            .collect(Collectors.toList()))
                    .build();

        } catch (Exception e) {
            log.error("Failed to parse holiday from URL: {}", url, e);
            fetchLogRepository.log(year, url, "PARSE", "FAILED", e.getMessage(),
                    (int) (System.currentTimeMillis() - startTime));

            return ParseResponse.builder()
                    .status("FAILED")
                    .message("解析失败: " + e.getMessage())
                    .dayCount(0)
                    .days(Collections.emptyList())
                    .build();
        }
    }

    /**
     * 解析单个公文
     */
    private Map<LocalDate, HolidayDay> parsePaper(String url, int year) throws Exception {
        Map<LocalDate, HolidayDay> daysMap = new TreeMap<>();

        // 1. 检查是否有预解析数据
        if (HolidayConstants.PRE_PARSED_PAPERS.containsKey(url)) {
            log.info("Using pre-parsed data for: {}", url);
            List<DayResult> preParsed = HolidayConstants.PRE_PARSED_PAPERS.get(url);
            for (DayResult dr : preParsed) {
                HolidayDay day = new HolidayDay();
                day.setYear(dr.getDate().getYear());
                day.setHolidayName("特殊假期");
                day.setHolidayDate(dr.getDate());
                day.setIsOffDay(dr.isOffDay());
                day.setSourceUrl(url);
                daysMap.put(dr.getDate(), day);
            }
            return daysMap;
        }

        // 2. 爬取公文内容
        long fetchStart = System.currentTimeMillis();
        String paperContent = paperFetchService.fetchPaperContent(url);
        fetchLogRepository.log(year, url, "FETCH", "SUCCESS", null,
                (int) (System.currentTimeMillis() - fetchStart));

        // 3. 提取规则
        long ruleStart = System.currentTimeMillis();
        List<Rule> rules = ruleExtractService.extractRules(paperContent);
        fetchLogRepository.log(year, url, "PARSE", "SUCCESS",
                "Extracted " + rules.size() + " rules",
                (int) (System.currentTimeMillis() - ruleStart));

        // 4. 解析每个规则的描述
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
                    daysMap.put(dr.getDate(), day);
                }
            } catch (Exception e) {
                log.error("Failed to parse rule: {} - {}", rule.getName(), rule.getDescription(), e);
                fetchLogRepository.log(year, url, "PARSE", "FAILED",
                        "Rule: " + rule.getName() + ", Error: " + e.getMessage(), null);
            }
        }

        return daysMap;
    }

    /**
     * 保存数据到数据库
     */
    private void saveToDatabase(int year, String url, List<HolidayDay> days) {
        // 删除该年份的旧数据
        holidayDayRepository.deleteByYear(year);
        paperUrlRepository.deleteByYear(year);

        // 插入新数据
        if (!days.isEmpty()) {
            holidayDayRepository.batchInsert(days);
        }

        // 保存公文URL
        PaperUrl paperUrl = new PaperUrl();
        paperUrl.setYear(year);
        paperUrl.setUrl(url);
        paperUrl.setIsPreParsed(HolidayConstants.PRE_PARSED_PAPERS.containsKey(url));
        paperUrlRepository.save(paperUrl);

        log.info("Saved {} days and 1 paper URL for year {}", days.size(), year);
    }
}
