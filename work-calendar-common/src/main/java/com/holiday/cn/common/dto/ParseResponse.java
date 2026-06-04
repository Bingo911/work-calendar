package com.holiday.cn.common.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

/**
 * 假期解析响应
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ParseResponse {

    /**
     * 解析状态：SUCCESS/FAILED
     */
    private String status;

    /**
     * 消息
     */
    private String message;

    /**
     * 解析到的假期数量
     */
    private Integer dayCount;

    /**
     * 假期明细
     */
    private List<DayInfo> days;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DayInfo {
        private String holidayName;
        private LocalDate holidayDate;
        private Boolean isOffDay;
    }
}
