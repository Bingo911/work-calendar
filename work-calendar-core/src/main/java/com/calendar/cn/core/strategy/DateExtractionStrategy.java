package com.calendar.cn.core.strategy;

import com.calendar.cn.core.service.DateContextService;

import java.util.List;

/**
 * 日期提取策略接口
 */
public interface DateExtractionStrategy {

    /**
     * 从文本中提取日期列表
     *
     * @param text    待提取的文本
     * @param context 日期上下文
     * @return 提取到的日期列表
     */
    List<ExtractionResult> extract(String text, DateContextService context);

    /**
     * 提取结果
     */
    class ExtractionResult {
        private final int year;
        private final Integer month;
        private final int day;

        public ExtractionResult(int year, Integer month, int day) {
            this.year = year;
            this.month = month;
            this.day = day;
        }

        public int getYear() { return year; }
        public Integer getMonth() { return month; }
        public int getDay() { return day; }
    }
}
