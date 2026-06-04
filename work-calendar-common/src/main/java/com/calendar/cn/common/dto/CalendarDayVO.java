package com.calendar.cn.common.dto;

import lombok.Builder;
import lombok.Data;

/**
 * 鏃ュ巻鏃ユ湡璇︽儏
 */
@Data
@Builder
public class CalendarDayVO {

    /** 鏃ユ湡锛屾牸寮?yyyy-MM-dd */
    private String date;

    /** 鍑犲彿 */
    private int dayOfMonth;

    /** 鏄熸湡鍑狅紝濡?鍛ㄤ竴" */
    private String dayOfWeek;

    /** 鏄惁宸ヤ綔鏃ワ紙宸叉帓闄ゅ懆鏈€佽妭鍋囨棩锛屽苟璁″叆琛ョ彮锛?*/
    private boolean workday;

    /** 鑺傚亣鏃ュ悕绉帮紝澶氫釜浠ラ€楀彿鍒嗛殧锛涢潪鑺傚亣鏃ヤ负 null */
    private String holidayName;
}
