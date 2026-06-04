package com.calendar.cn.app.controller;

import com.calendar.cn.common.dto.CalendarDayVO;
import com.calendar.cn.core.service.CalendarService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 月历查询接口
 */
@Slf4j
@RestController
@RequestMapping("/api/calendar")
@RequiredArgsConstructor
public class CalendarController {

    private final CalendarService calendarService;

    /**
     * 查询指定年月的日历详情
     *
     * @param year  年份，如 2025
     * @param month 月份，1-12
     * @return 当月每天的日历详情
     */
    @GetMapping("/{year}/{month}")
    public List<CalendarDayVO> getMonthCalendar(
            @PathVariable int year,
            @PathVariable int month) {
        log.info("查询月历: year={}, month={}", year, month);
        return calendarService.getMonthCalendar(year, month);
    }
}
