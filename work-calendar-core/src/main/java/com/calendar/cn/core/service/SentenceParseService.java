package com.calendar.cn.core.service;

import com.calendar.cn.common.model.DayResult;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 句子解析服务
 * 对应 Python: SentenceParser
 *
 * 三种语义规则：
 * 1. _parse_rest_1: 以"放假/补休/调休/公休"结尾 → 休息日
 * 2. _parse_work_1: 以"上班"结尾 → 工作日
 * 3. _parse_shift_1: "A调至B" → A工作日, B休息日
 */
@Slf4j
public class SentenceParseService {

    private static final Pattern REST_PATTERN = Pattern.compile(
            "(.+)(放假|补休|调休|公休)+(?:\\d+天)?$"
    );

    private static final Pattern WORK_PATTERN = Pattern.compile(
            "(.+)上班$"
    );

    private static final Pattern SHIFT_PATTERN = Pattern.compile(
            "(.+)调至(.+)"
    );

    private final DateExtractService dateExtractService;
    private final DateContextService context;
    private final String sentence;

    public SentenceParseService(DateExtractService dateExtractService,
                                DateContextService context,
                                String sentence) {
        this.dateExtractService = dateExtractService;
        this.context = context;
        this.sentence = sentence;
    }

    /**
     * 解析句子，返回日期结果列表
     * 对应 Python: SentenceParser.parse
     */
    public List<DayResult> parse() {
        List<DayResult> results = new ArrayList<>();

        // 依次尝试三种解析方法
        results.addAll(parseRest());
        if (!results.isEmpty()) {
            return results;
        }

        results.addAll(parseWork());
        if (!results.isEmpty()) {
            return results;
        }

        results.addAll(parseShift());
        return results;
    }

    /**
     * 解析休息日
     * 对应 Python: _parse_rest_1
     * 以"不"开头的句子跳过（如"不调休"）
     * 匹配以"放假/补休/调休/公休"结尾的句子
     */
    private List<DayResult> parseRest() {
        List<DayResult> results = new ArrayList<>();
        if (sentence.startsWith("不")) {
            return results;
        }

        Matcher matcher = REST_PATTERN.matcher(sentence);
        if (matcher.matches()) {
            String dateText = matcher.group(1);
            try {
                List<LocalDate> dates = dateExtractService.extractDates(dateText, context);
                for (LocalDate date : dates) {
                    results.add(new DayResult(date, true));
                }
            } catch (UnsupportedOperationException e) {
                log.debug("Failed to extract rest dates from: {}", dateText);
            }
        }
        return results;
    }

    /**
     * 解析工作日
     * 对应 Python: _parse_work_1
     * 匹配以"上班"结尾的句子
     */
    private List<DayResult> parseWork() {
        List<DayResult> results = new ArrayList<>();
        Matcher matcher = WORK_PATTERN.matcher(sentence);
        if (matcher.matches()) {
            String dateText = matcher.group(1);
            try {
                List<LocalDate> dates = dateExtractService.extractDates(dateText, context);
                for (LocalDate date : dates) {
                    results.add(new DayResult(date, false));
                }
            } catch (UnsupportedOperationException e) {
                log.debug("Failed to extract work dates from: {}", dateText);
            }
        }
        return results;
    }

    /**
     * 解析调休
     * 对应 Python: _parse_shift_1
     * 匹配"A调至B"格式：A为工作日，B为休息日
     */
    private List<DayResult> parseShift() {
        List<DayResult> results = new ArrayList<>();
        Matcher matcher = SHIFT_PATTERN.matcher(sentence);
        if (matcher.matches()) {
            String fromText = matcher.group(1);
            String toText = matcher.group(2);
            try {
                List<LocalDate> fromDates = dateExtractService.extractDates(fromText, context);
                for (LocalDate date : fromDates) {
                    results.add(new DayResult(date, false)); // 调出 = 上班
                }
                List<LocalDate> toDates = dateExtractService.extractDates(toText, context);
                for (LocalDate date : toDates) {
                    results.add(new DayResult(date, true));  // 调入 = 休息
                }
            } catch (UnsupportedOperationException e) {
                log.debug("Failed to extract shift dates from: {} / {}", fromText, toText);
            }
        }
        return results;
    }
}
