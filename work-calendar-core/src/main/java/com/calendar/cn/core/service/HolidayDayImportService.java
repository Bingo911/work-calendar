package com.calendar.cn.core.service;

import com.alibaba.excel.EasyExcel;
import com.calendar.cn.common.dto.HolidayDayImportDTO;
import com.calendar.cn.common.dto.ImportResult;
import com.calendar.cn.common.model.HolidayDay;
import com.calendar.cn.infrastructure.repository.HolidayDayRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

/**
 * 节假日明细导入服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class HolidayDayImportService {

    private final HolidayDayRepository holidayDayRepository;

    /**
     * 批量导入节假日数据
     */
    @Transactional(rollbackFor = Exception.class)
    public ImportResult importFromExcel(MultipartFile file) {
        ImportResult result = ImportResult.builder()
                .successCount(0)
                .failCount(0)
                .errors(new ArrayList<>())
                .build();

        try {
            List<HolidayDayImportDTO> dataList = EasyExcel.read(file.getInputStream())
                    .head(HolidayDayImportDTO.class)
                    .sheet()
                    .doReadSync();

            if (dataList == null || dataList.isEmpty()) {
                result.getErrors().add("Excel文件为空");
                return result;
            }

            int rowNum = 2; // 从第2行开始（第1行是标题）
            for (HolidayDayImportDTO dto : dataList) {
                try {
                    validateAndSave(dto, rowNum);
                    result.setSuccessCount(result.getSuccessCount() + 1);
                } catch (Exception e) {
                    result.setFailCount(result.getFailCount() + 1);
                    result.getErrors().add("第" + rowNum + "行：" + e.getMessage());
                    log.error("导入第{}行数据失败", rowNum, e);
                }
                rowNum++;
            }

        } catch (Exception e) {
            log.error("导入Excel失败", e);
            result.getErrors().add("文件读取失败：" + e.getMessage());
        }

        return result;
    }

    /**
     * 校验并保存数据
     */
    private void validateAndSave(HolidayDayImportDTO dto, int rowNum) {
        // 校验必填字段
        if (dto.getYear() == null) {
            throw new IllegalArgumentException("年份不能为空");
        }
        if (dto.getHolidayName() == null || dto.getHolidayName().trim().isEmpty()) {
            throw new IllegalArgumentException("节日名称不能为空");
        }
        if (dto.getHolidayDate() == null) {
            throw new IllegalArgumentException("日期不能为空");
        }
        if (dto.getIsOffDay() == null || dto.getIsOffDay().trim().isEmpty()) {
            throw new IllegalArgumentException("是否休息日不能为空");
        }

        // 校验是否休息日字段
        Boolean isOffDay;
        String isOffDayStr = dto.getIsOffDay().trim();
        if ("是".equals(isOffDayStr) || "1".equals(isOffDayStr) || "true".equalsIgnoreCase(isOffDayStr)) {
            isOffDay = true;
        } else if ("否".equals(isOffDayStr) || "0".equals(isOffDayStr) || "false".equalsIgnoreCase(isOffDayStr)) {
            isOffDay = false;
        } else {
            throw new IllegalArgumentException("是否休息日格式错误，应为：是/否 或 1/0");
        }

        // 转换并保存
        HolidayDay holidayDay = new HolidayDay();
        holidayDay.setYear(dto.getYear());
        holidayDay.setHolidayName(dto.getHolidayName().trim());
        holidayDay.setHolidayDate(dto.getHolidayDate().toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDate());
        holidayDay.setIsOffDay(isOffDay);
        holidayDay.setSourceUrl(dto.getSourceUrl());

        holidayDayRepository.insert(holidayDay);
    }
}
