package com.calendar.cn.core.service;

import com.calendar.cn.common.model.HolidayDay;
import com.calendar.cn.infrastructure.repository.HolidayDayRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

/**
 * 节假日明细服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class HolidayDayService {

    private final HolidayDayRepository holidayDayRepository;

    /**
     * 根据ID查询
     */
    public HolidayDay getById(Long id) {
        return holidayDayRepository.getById(id);
    }

    /**
     * 根据年份查询
     */
    public List<HolidayDay> listByYear(Integer year) {
        return holidayDayRepository.getByYear(year);
    }

    /**
     * 根据日期范围查询
     */
    public List<HolidayDay> listByDateRange(LocalDate startDate, LocalDate endDate) {
        return holidayDayRepository.getByDateRange(startDate, endDate);
    }

    /**
     * 查询所有
     */
    public List<HolidayDay> listAll() {
        return holidayDayRepository.listAll();
    }

    /**
     * 新增
     */
    public Long create(HolidayDay holidayDay) {
        return holidayDayRepository.insert(holidayDay);
    }

    /**
     * 更新
     */
    public boolean update(HolidayDay holidayDay) {
        return holidayDayRepository.update(holidayDay);
    }

    /**
     * 删除
     */
    public boolean deleteById(Long id) {
        return holidayDayRepository.deleteById(id);
    }

    /**
     * 批量删除
     */
    public boolean deleteByIds(List<Long> ids) {
        return holidayDayRepository.deleteByIds(ids);
    }

    /**
     * 删除指定年份的所有数据
     */
    public int deleteByYear(Integer year) {
        holidayDayRepository.deleteByYear(year);
        return 1;
    }
}
