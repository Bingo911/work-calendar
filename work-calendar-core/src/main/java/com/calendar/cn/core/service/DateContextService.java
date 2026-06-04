package com.calendar.cn.core.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 日期上下文服务
 * 对应 Python: DescriptionParser 的日期上下文逻辑（get_date + date_history）
 *
 * 核心功能：
 * 1. 月份继承：month 为 null 时，继承 dateHistory 最后一条的月份
 * 2. 12月跨年：当前历史日期都在2月前，12月归入上一年
 * 3. 年份默认：year 为 null 时使用上下文年份
 */
public class DateContextService {

    private final int contextYear;
    private final List<LocalDate> dateHistory;

    public DateContextService(int contextYear) {
        this.contextYear = contextYear;
        this.dateHistory = new ArrayList<>();
    }

    /**
     * 解析日期，处理月份继承和跨年
     * 对应 Python: DescriptionParser.get_date
     */
    public LocalDate resolveDate(Integer year, Integer month, int day) {
        if (day == 0) {
            throw new IllegalArgumentException("No day specified");
        }

        // 1. 月份继承：month 为 null 时，继承 dateHistory 最后一条的月份
        if (month == null && !dateHistory.isEmpty()) {
            month = dateHistory.get(dateHistory.size() - 1).getMonthValue();
        }

        // 2. 12月跨年：当前历史日期都在2月1日之前，12月归入上一年
        if (year == null && month != null && month == 12
                && !dateHistory.isEmpty()
                && Collections.max(dateHistory).isBefore(LocalDate.of(contextYear, 2, 1))) {
            year = contextYear - 1;
        }

        // 3. 年份默认
        if (year == null) {
            year = contextYear;
        }

        return LocalDate.of(year, month, day);
    }

    public void addToHistory(LocalDate date) {
        dateHistory.add(date);
    }

    public boolean isDateInHistory(LocalDate date) {
        return dateHistory.contains(date);
    }

    public List<LocalDate> getDateHistory() {
        return dateHistory;
    }

    public int getContextYear() {
        return contextYear;
    }
}
