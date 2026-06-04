package com.calendar.cn.infrastructure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.calendar.cn.common.model.HolidayDay;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface HolidayDayMapper extends BaseMapper<HolidayDay> {

    @Delete("DELETE FROM holiday_day WHERE year = #{year}")
    int deleteByYear(int year);

    @Select("SELECT * FROM holiday_day WHERE year = #{year} ORDER BY holiday_date")
    List<HolidayDay> selectByYear(int year);
}
