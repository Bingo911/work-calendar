package com.calendar.cn.common.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * 句子解析结果：日期 + 是否休息日
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DayResult {
    private LocalDate date;
    private boolean isOffDay;
}
