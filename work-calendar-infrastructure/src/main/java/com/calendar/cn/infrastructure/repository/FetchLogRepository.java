package com.calendar.cn.infrastructure.repository;

import com.calendar.cn.common.model.FetchLog;
import com.calendar.cn.infrastructure.mapper.FetchLogMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

@Slf4j
@Repository
@RequiredArgsConstructor
public class FetchLogRepository {

    private final FetchLogMapper mapper;

    public void log(int year, String paperUrl, String action, String status, String message, Integer durationMs) {
        FetchLog entity = new FetchLog();
        entity.setYear(year);
        entity.setPaperUrl(paperUrl);
        entity.setAction(action);
        entity.setStatus(status);
        entity.setMessage(message);
        entity.setDurationMs(durationMs);
        mapper.insert(entity);
    }
}
