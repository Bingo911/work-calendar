package com.calendar.cn.infrastructure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.calendar.cn.common.model.PaperUrl;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface PaperUrlMapper extends BaseMapper<PaperUrl> {

    @Delete("DELETE FROM paper_url WHERE year = #{year}")
    int deleteByYear(int year);

    @Select("SELECT * FROM paper_url WHERE year = #{year}")
    List<PaperUrl> selectByYear(int year);
}
