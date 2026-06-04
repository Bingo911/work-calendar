package com.calendar.cn.app.controller;

import com.alibaba.excel.EasyExcel;
import com.calendar.cn.common.dto.HolidayDayImportDTO;
import com.calendar.cn.common.dto.ImportResult;
import com.calendar.cn.common.model.HolidayDay;
import com.calendar.cn.core.service.HolidayDayImportService;
import com.calendar.cn.core.service.HolidayDayService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * 节假日明细接口
 */
@Slf4j
@RestController
@RequestMapping("/api/holiday-day")
@RequiredArgsConstructor
public class HolidayDayController {

    private final HolidayDayService holidayDayService;
    private final HolidayDayImportService holidayDayImportService;

    /**
     * 根据ID查询
     */
    @GetMapping("/{id}")
    public HolidayDay getById(@PathVariable Long id) {
        log.info("查询节假日明细: id={}", id);
        return holidayDayService.getById(id);
    }

    /**
     * 根据年份查询
     */
    @GetMapping("/year/{year}")
    public List<HolidayDay> listByYear(@PathVariable Integer year) {
        log.info("查询年份节假日: year={}", year);
        return holidayDayService.listByYear(year);
    }

    /**
     * 根据日期范围查询
     */
    @GetMapping("/range")
    public List<HolidayDay> listByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        log.info("查询日期范围节假日: startDate={}, endDate={}", startDate, endDate);
        return holidayDayService.listByDateRange(startDate, endDate);
    }

    /**
     * 查询所有
     */
    @GetMapping("/list")
    public List<HolidayDay> listAll() {
        log.info("查询所有节假日明细");
        return holidayDayService.listAll();
    }

    /**
     * 新增
     */
    @PostMapping
    public Long create(@RequestBody HolidayDay holidayDay) {
        log.info("新增节假日明细: {}", holidayDay);
        return holidayDayService.create(holidayDay);
    }

    /**
     * 更新
     */
    @PutMapping
    public boolean update(@RequestBody HolidayDay holidayDay) {
        log.info("更新节假日明细: {}", holidayDay);
        return holidayDayService.update(holidayDay);
    }

    /**
     * 删除
     */
    @DeleteMapping("/{id}")
    public boolean deleteById(@PathVariable Long id) {
        log.info("删除节假日明细: id={}", id);
        return holidayDayService.deleteById(id);
    }

    /**
     * 批量删除
     */
    @DeleteMapping("/batch")
    public boolean deleteByIds(@RequestBody List<Long> ids) {
        log.info("批量删除节假日明细: ids={}", ids);
        return holidayDayService.deleteByIds(ids);
    }

    /**
     * 删除指定年份的所有数据
     */
    @DeleteMapping("/year/{year}")
    public int deleteByYear(@PathVariable Integer year) {
        log.info("删除年份节假日: year={}", year);
        return holidayDayService.deleteByYear(year);
    }

    /**
     * 下载导入模板
     */
    @GetMapping("/template")
    public void downloadTemplate(HttpServletResponse response) throws IOException {
        log.info("下载导入模板");

        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        String fileName = URLEncoder.encode("节假日明细导入模板", "UTF-8").replaceAll("\\+", "%20");
        response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");

        // 创建示例数据
        List<HolidayDayImportDTO> data = new ArrayList<>();
        HolidayDayImportDTO example = new HolidayDayImportDTO();
        example.setYear(2025);
        example.setHolidayName("春节");
        example.setHolidayDate(java.sql.Date.valueOf("2025-01-29"));
        example.setIsOffDay("是");
        example.setSourceUrl("http://www.gov.cn/zhengce/example");
        data.add(example);

        EasyExcel.write(response.getOutputStream(), HolidayDayImportDTO.class)
                .sheet("节假日明细")
                .doWrite(data);
    }

    /**
     * 批量导入
     */
    @PostMapping("/import")
    public ImportResult importFromExcel(@RequestParam("file") MultipartFile file) {
        log.info("批量导入节假日: fileName={}", file.getOriginalFilename());
        return holidayDayImportService.importFromExcel(file);
    }
}
