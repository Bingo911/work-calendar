package com.calendar.cn.infrastructure.repository;

import com.calendar.cn.common.model.PaperUrl;
import com.calendar.cn.infrastructure.mapper.PaperUrlMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.util.List;

@Slf4j
@Repository
@RequiredArgsConstructor
public class PaperUrlRepository {

    private final PaperUrlMapper mapper;

    public List<PaperUrl> getByYear(int year) {
        return mapper.selectByYear(year);
    }

    public void deleteByYear(int year) {
        mapper.deleteByYear(year);
    }

    public void save(PaperUrl entity) {
        mapper.insert(entity);
    }

    public void batchInsert(List<PaperUrl> urls) {
        if (urls == null || urls.isEmpty()) {
            return;
        }
        for (PaperUrl url : urls) {
            mapper.insert(url);
        }
    }
}
