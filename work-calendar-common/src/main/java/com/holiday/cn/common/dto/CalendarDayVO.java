package com.holiday.cn.common.dto;

import lombok.Builder;
import lombok.Data;

/**
 * 日历日期详情
 */
@Data
@Builder
public class CalendarDayVO {

    /** 日期，格式 yyyy-MM-dd */
    private String date;

    /** 几号 */
    private int dayOfMonth;

    /** 星期几，如"周一" */
    private String dayOfWeek;

    /** 是否工作日（已排除周末、节假日，并计入补班） */
    private boolean workday;

    /** 节假日名称，多个以逗号分隔；非节假日为 null */
    private String holidayName;
}
