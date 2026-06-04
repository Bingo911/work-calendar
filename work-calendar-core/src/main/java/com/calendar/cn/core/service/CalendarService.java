package com.calendar.cn.core.service;

import com.calendar.cn.common.dto.CalendarDayVO;
import com.calendar.cn.common.model.HolidayDay;
import com.calendar.cn.infrastructure.repository.HolidayDayRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 月历查询服务
 */
@Service
@RequiredArgsConstructor
public class CalendarService {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private static final String[] WEEK_NAMES = {"", "周一", "周二", "周三", "周四", "周五", "周六", "周日"};

    private final HolidayDayRepository holidayDayRepository;

    /**
     * 查询指定年月的日历详情
     *
     * @param year  年份
     * @param month 月份（1-12）
     * @return 当月每天的日历详情列表
     */
    public List<CalendarDayVO> getMonthCalendar(int year, int month) {
        // 查出当月所有 holiday_day 记录，按日期分组
        List<HolidayDay> holidayDays = holidayDayRepository.getByMonth(year, month);
        Map<LocalDate, List<HolidayDay>> holidayMap = holidayDays.stream()
                .collect(Collectors.groupingBy(HolidayDay::getHolidayDate));

        LocalDate start = LocalDate.of(year, month, 1);
        int daysInMonth = start.lengthOfMonth();

        List<CalendarDayVO> result = new ArrayList<>(daysInMonth);
        for (int day = 1; day <= daysInMonth; day++) {
            LocalDate date = LocalDate.of(year, month, day);
            List<HolidayDay> records = holidayMap.get(date);

            boolean workday;
            String holidayName = null;

            if (records != null && !records.isEmpty()) {
                // 有记录：is_off_day=1 是休息日，is_off_day=0 是补班（工作日）
                boolean hasOffDay = records.stream().anyMatch(HolidayDay::getIsOffDay);
                workday = !hasOffDay;
                if (hasOffDay) {
                    // 节假日：名称去重后逗号拼接
                    holidayName = records.stream()
                            .filter(HolidayDay::getIsOffDay)
                            .map(HolidayDay::getHolidayName)
                            .distinct()
                            .collect(Collectors.joining("，"));
                } else {
                    // 补班：名称加"(调休)"后缀，去重后逗号拼接
                    holidayName = records.stream()
                            .map(h -> h.getHolidayName() + "(补班)")
                            .distinct()
                            .collect(Collectors.joining("，"));
                }
            } else {
                // 无记录：周一到周五是工作日，周六周日是非工作日
                DayOfWeek dow = date.getDayOfWeek();
                workday = (dow != DayOfWeek.SATURDAY && dow != DayOfWeek.SUNDAY);
            }

            result.add(CalendarDayVO.builder()
                    .date(date.format(DATE_FMT))
                    .dayOfMonth(day)
                    .dayOfWeek(WEEK_NAMES[date.getDayOfWeek().getValue()])
                    .workday(workday)
                    .holidayName(holidayName)
                    .build());
        }
        return result;
    }
}
