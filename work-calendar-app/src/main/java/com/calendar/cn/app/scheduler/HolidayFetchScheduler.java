package com.calendar.cn.app.scheduler;

import com.calendar.cn.core.service.HolidayFetchService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 节假日数据抓取定时任务
 * 默认每月 1 号凌晨 3 点执行，可通过配置 holiday.cron 调整
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class HolidayFetchScheduler {

    private final HolidayFetchService holidayFetchService;

    /**
     * 定时同步任务
     * cron 默认：0 0 3 1 * ?（每月 1 号凌晨 3 点）
     * 可在 bootstrap.yml 或 Nacos 中通过 holiday.cron 覆盖
     */
    @Scheduled(cron = "${holiday.cron:0 0 3 1 * ?}")
    public void monthlyFetch() {
        log.info("=== Monthly holiday fetch started ===");
        try {
            holidayFetchService.fetchCurrentAndNextYear();
            log.info("=== Monthly holiday fetch completed ===");
        } catch (Exception e) {
            log.error("=== Monthly holiday fetch failed ===", e);
        }
    }
}
