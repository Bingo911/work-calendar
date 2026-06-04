package com.calendar.cn.common.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

/**
 * 鍋囨湡瑙ｆ瀽鍝嶅簲
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ParseResponse {

    /**
     * 瑙ｆ瀽鐘舵€侊細SUCCESS/FAILED
     */
    private String status;

    /**
     * 娑堟伅
     */
    private String message;

    /**
     * 瑙ｆ瀽鍒扮殑鍋囨湡鏁伴噺
     */
    private Integer dayCount;

    /**
     * 鍋囨湡鏄庣粏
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
