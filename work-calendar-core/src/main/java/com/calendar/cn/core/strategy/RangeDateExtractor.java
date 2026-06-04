package com.calendar.cn.core.strategy;

import com.calendar.cn.core.service.DateContextService;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 日期范围提取
 * 对应 Python: SentenceParser._extract_dates_2
 *
 * 正则: (?:(\d+)年)?(?:(\d+)月)?(\d+)日(?:至|-|—)(?:(\d+)年)?(?:(\d+)月)?(\d+)日
 * 匹配: "1月1日至3日", "2007年12月30日—2008年1月1日"
 * 生成范围内所有日期（含首尾）
 */
public class RangeDateExtractor implements DateExtractionStrategy {

    // 注意：字符类中 - 放末尾或转义，避免歧义
    private static final Pattern PATTERN = Pattern.compile(
            "(?:(\\d+)年)?(?:(\\d+)月)?(\\d+)日(?:至|—|-)(?:(\\d+)年)?(?:(\\d+)月)?(\\d+)日"
    );

    @Override
    public List<ExtractionResult> extract(String text, DateContextService context) {
        // 先剥离全角括号内容，和 Python 逻辑一致
        String cleaned = text.replaceAll("（.+?）", "");

        List<ExtractionResult> results = new ArrayList<>();
        Matcher matcher = PATTERN.matcher(cleaned);
        while (matcher.find()) {
            Integer startYear = matcher.group(1) != null ? Integer.parseInt(matcher.group(1)) : null;
            Integer startMonth = matcher.group(2) != null ? Integer.parseInt(matcher.group(2)) : null;
            int startDay = Integer.parseInt(matcher.group(3));

            Integer endYear = matcher.group(4) != null ? Integer.parseInt(matcher.group(4)) : null;
            Integer endMonth = matcher.group(5) != null ? Integer.parseInt(matcher.group(5)) : null;
            int endDay = Integer.parseInt(matcher.group(6));

            LocalDate startDate = context.resolveDate(startYear, startMonth, startDay);
            LocalDate endDate = context.resolveDate(endYear, endMonth, endDay);

            long daysBetween = ChronoUnit.DAYS.between(startDate, endDate) + 1;
            for (int i = 0; i < daysBetween; i++) {
                LocalDate d = startDate.plusDays(i);
                results.add(new ExtractionResult(d.getYear(), d.getMonthValue(), d.getDayOfMonth()));
            }
        }
        return results;
    }
}
