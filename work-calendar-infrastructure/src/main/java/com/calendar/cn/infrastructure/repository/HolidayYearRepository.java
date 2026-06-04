package com.calendar.cn.infrastructure.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.calendar.cn.common.model.HolidayYear;
import com.calendar.cn.infrastructure.mapper.HolidayYearMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Repository
@RequiredArgsConstructor
public class HolidayYearRepository {

    private final HolidayYearMapper mapper;

    public HolidayYear getByYear(int year) {
        return mapper.selectOne(new LambdaQueryWrapper<HolidayYear>().eq(HolidayYear::getYear, year));
    }

    public void saveOrUpdate(HolidayYear entity) {
        HolidayYear existing = getByYear(entity.getYear());
        if (existing == null) {
            mapper.insert(entity);
        } else {
            entity.setId(existing.getId());
            mapper.updateById(entity);
        }
    }

    public List<HolidayYear> listPendingYears() {
        return mapper.selectList(new LambdaQueryWrapper<HolidayYear>()
                .eq(HolidayYear::getFetchStatus, "PENDING"));
    }

    public void markSuccess(int year) {
        HolidayYear entity = getByYear(year);
        if (entity == null) {
            entity = new HolidayYear();
            entity.setYear(year);
        }
        entity.setFetchStatus("SUCCESS");
        entity.setFetchTime(LocalDateTime.now());
        entity.setErrorMessage(null);
        saveOrUpdate(entity);
    }

    public void markFailed(int year, String errorMessage) {
        HolidayYear entity = getByYear(year);
        if (entity == null) {
            entity = new HolidayYear();
            entity.setYear(year);
        }
        entity.setFetchStatus("FAILED");
        entity.setErrorMessage(errorMessage != null && errorMessage.length() > 500
                ? errorMessage.substring(0, 500) : errorMessage);
        saveOrUpdate(entity);
    }
}
