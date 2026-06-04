package com.calendar.cn.core.strategy;

import com.calendar.cn.core.service.DateContextService;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 多日期提取（顿号分隔）
 * 对应 Python: SentenceParser._extract_dates_3
 *
 * Python 原始正则对重复捕获组返回多组，Java Matcher 不支持此行为。
 * 解决方案：先用整体正则匹配包含 "、" 的日期片段，
 * 再按 "、" 拆分，对每段复用 SingleDateExtractor 的单日期正则。
 * 效果与 Python 完全一致，且更易维护。
 */
public class MultiDateExtractor implements DateExtractionStrategy {

    /**
     * 整体匹配：至少两个用 "、" 连接的日期
     * 用于确认文本中包含多日期模式
     */
    private static final Pattern MULTI_DATE_PATTERN = Pattern.compile(
            "(?:(\\d+)年)?(?:(\\d+)月)?(\\d+)日(?:（[^）]+）)?(?:、(?:(\\d+)年)?(?:(\\d+)月)?(\\d+)日(?:（[^）]+）)?)+"
    );

    @Override
    public List<ExtractionResult> extract(String text, DateContextService context) {
        // 先剥离全角括号内容
        String cleaned = text.replaceAll("（.+?）", "");

        List<ExtractionResult> results = new ArrayList<>();
        Matcher matcher = MULTI_DATE_PATTERN.matcher(cleaned);
        while (matcher.find()) {
            String matchedText = matcher.group();
            // 按 "、" 拆分，对每段用单日期正则提取
            String[] parts = matchedText.split("、");
            for (String part : parts) {
                List<LocalDate> dates = SingleDateExtractor.extractDates(part, context);
                for (LocalDate d : dates) {
                    results.add(new ExtractionResult(d.getYear(), d.getMonthValue(), d.getDayOfMonth()));
                }
            }
        }
        return results;
    }
}
