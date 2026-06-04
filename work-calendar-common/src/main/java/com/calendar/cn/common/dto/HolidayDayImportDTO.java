package com.calendar.cn.common.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.format.DateTimeFormat;
import lombok.Data;

import java.util.Date;

/**
 * 节假日明细导入DTO
 */
@Data
public class HolidayDayImportDTO {

    @ExcelProperty(value = "年份", index = 0)
    private Integer year;

    @ExcelProperty(value = "节日名称", index = 1)
    private String holidayName;

    @ExcelProperty(value = "日期", index = 2)
    @DateTimeFormat("yyyy-MM-dd")
    private Date holidayDate;

    @ExcelProperty(value = "是否休息日", index = 3)
    private String isOffDay;

    @ExcelProperty(value = "来源URL", index = 4)
    private String sourceUrl;
}
