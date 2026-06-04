package com.calendar.cn.core.service;

import com.calendar.cn.core.strategy.DateExtractionStrategy;
import com.calendar.cn.core.strategy.MultiDateExtractor;
import com.calendar.cn.core.strategy.RangeDateExtractor;
import com.calendar.cn.core.strategy.SingleDateExtractor;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * 日期提取服务
 * 对应 Python: SentenceParser.extract_dates
 *
 * 统一调度三种日期提取策略，处理去重和 dateHistory 维护
 */
@Slf4j
public class DateExtractService {

    private final List<DateExtractionStrategy> strategies;

    public DateExtractService() {
        this.strategies = new ArrayList<>();
        this.strategies.add(new SingleDateExtractor());
        this.strategies.add(new RangeDateExtractor());
        this.strategies.add(new MultiDateExtractor());
    }

    /**
     * 从文本中提取日期
     * 对应 Python: SentenceParser.extract_dates
     *
     * @param text    待提取文本
     * @param context 日期上下文
     * @return 提取到的日期列表（去重，但仍然加入 dateHistory 用于上下文继承）
     */
    public List<LocalDate> extractDates(String text, DateContextService context) {
        // 半角括号转全角
        text = text.replace("(", "（").replace(")", "）");

        List<LocalDate> results = new ArrayList<>();
        int totalCount = 0;

        for (DateExtractionStrategy strategy : strategies) {
            List<DateExtractionStrategy.ExtractionResult> extractions = strategy.extract(text, context);
            for (DateExtractionStrategy.ExtractionResult er : extractions) {
                totalCount++;
                Integer year = er.getYear() != -1 ? er.getYear() : null;
                LocalDate date = context.resolveDate(year, er.getMonth(), er.getDay());

                boolean isSeen = context.isDateInHistory(date);
                context.addToHistory(date);

                // 去重：已见过的日期不重复返回，但仍然加入 history 用于上下文
                if (!isSeen) {
                    results.add(date);
                }
            }
        }

        if (totalCount == 0) {
            throw new UnsupportedOperationException("Can not extract dates from: " + text);
        }

        return results;
    }
}
