package com.calendar.cn.app.controller;

import com.calendar.cn.common.dto.ParseRequest;
import com.calendar.cn.common.dto.ParseResponse;
import com.calendar.cn.core.service.HolidayParseService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 假期解析接口
 */
@Slf4j
@RestController
@RequestMapping("/api/holiday")
@RequiredArgsConstructor
public class HolidayParseController {

    private final HolidayParseService holidayParseService;

    /**
     * 根据假期通知URL解析并保存假期数据
     *
     * @param request url: 假期通知网址, year: 年份
     * @return 解析结果
     */
    @PostMapping("/parse")
    public ParseResponse parse(@Validated @RequestBody ParseRequest request) {
        log.info("Received parse request: url={}, year={}", request.getUrl(), request.getYear());
        return holidayParseService.parseAndSave(request.getUrl(), request.getYear());
    }
}
