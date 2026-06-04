package com.calendar.cn.common.model;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 骞村害鎶撳彇鐘舵€佸疄浣? */
@Data
@TableName("holiday_year")
public class HolidayYear {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Integer year;

    private String fetchStatus;

    private LocalDateTime fetchTime;

    private String errorMessage;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime gmtCreate;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime gmtModified;
}
