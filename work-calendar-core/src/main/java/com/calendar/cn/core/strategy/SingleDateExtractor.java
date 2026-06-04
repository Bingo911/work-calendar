package com.calendar.cn.core.strategy;

import com.calendar.cn.core.service.DateContextService;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 单日期提取
 * 对应 Python: SentenceParser._extract_dates_1
 *
 * 正则: (?:(\d+)年)?(?:(\d+)月)?(\d+)日
 * 匹配: "1月1日", "2019年1月1日", "1日"(继承月份)
 */
public class SingleDateExtractor implements DateExtractionStrategy {

    private static final Pattern PATTERN = Pattern.compile(
            "(?:(\\d+)年)?(?:(\\d+)月)?(\\d+)日"
    );

    @Override
    public List<ExtractionResult> extract(String text, DateContextService context) {
        List<ExtractionResult> results = new ArrayList<>();
        Matcher matcher = PATTERN.matcher(text);
        while (matcher.find()) {
            Integer year = matcher.group(1) != null ? Integer.parseInt(matcher.group(1)) : null;
            Integer month = matcher.group(2) != null ? Integer.parseInt(matcher.group(2)) : null;
            int day = Integer.parseInt(matcher.group(3));
            results.add(new ExtractionResult(year != null ? year : -1, month, day));
        }
        return results;
    }

    /**
     * 从文本段提取日期（用于 MultiDateExtractor 内部调用）
     * 返回解析后的 LocalDate 列表
     */
    public static List<java.time.LocalDate> extractDates(String text, DateContextService context) {
        List<java.time.LocalDate> dates = new ArrayList<>();
        Matcher matcher = PATTERN.matcher(text);
        while (matcher.find()) {
            Integer year = matcher.group(1) != null ? Integer.parseInt(matcher.group(1)) : null;
            Integer month = matcher.group(2) != null ? Integer.parseInt(matcher.group(2)) : null;
            int day = Integer.parseInt(matcher.group(3));
            dates.add(context.resolveDate(year, month, day));
        }
        return dates;
    }
}
