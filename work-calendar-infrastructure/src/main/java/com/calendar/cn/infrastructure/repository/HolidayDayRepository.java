package com.calendar.cn.infrastructure.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.calendar.cn.common.model.HolidayDay;
import com.calendar.cn.infrastructure.mapper.HolidayDayMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@Repository
@RequiredArgsConstructor
public class HolidayDayRepository {

    private final HolidayDayMapper mapper;

    public List<HolidayDay> getByYear(int year) {
        return mapper.selectByYear(year);
    }

    public void deleteByYear(int year) {
        mapper.deleteByYear(year);
    }

    public void batchInsert(List<HolidayDay> days) {
        if (days == null || days.isEmpty()) {
            return;
        }
        for (HolidayDay day : days) {
            mapper.insert(day);
        }
    }

    public HolidayDay getByDate(LocalDate date) {
        return mapper.selectOne(new LambdaQueryWrapper<HolidayDay>()
                .eq(HolidayDay::getHolidayDate, date)
                .last("LIMIT 1"));
    }

    public List<HolidayDay> getByMonth(int year, int month) {
        LocalDate start = LocalDate.of(year, month, 1);
        LocalDate end = start.withDayOfMonth(start.lengthOfMonth());
        return mapper.selectList(new LambdaQueryWrapper<HolidayDay>()
                .between(HolidayDay::getHolidayDate, start, end)
                .orderByAsc(HolidayDay::getHolidayDate));
    }

    public HolidayDay getById(Long id) {
        return mapper.selectById(id);
    }

    public List<HolidayDay> getByDateRange(LocalDate startDate, LocalDate endDate) {
        return mapper.selectList(new LambdaQueryWrapper<HolidayDay>()
                .between(HolidayDay::getHolidayDate, startDate, endDate)
                .orderByAsc(HolidayDay::getHolidayDate));
    }

    public List<HolidayDay> listAll() {
        return mapper.selectList(new LambdaQueryWrapper<HolidayDay>()
                .orderByAsc(HolidayDay::getHolidayDate));
    }

    public Long insert(HolidayDay holidayDay) {
        mapper.insert(holidayDay);
        return holidayDay.getId();
    }

    public boolean update(HolidayDay holidayDay) {
        return mapper.updateById(holidayDay) > 0;
    }

    public boolean deleteById(Long id) {
        return mapper.deleteById(id) > 0;
    }

    public boolean deleteByIds(List<Long> ids) {
        return mapper.deleteBatchIds(ids) > 0;
    }
}
