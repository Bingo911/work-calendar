package com.calendar.cn.common.model;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 抓取日志实体
 */
@Data
@TableName("fetch_log")
public class FetchLog {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Integer year;

    private String paperUrl;

    private String action;

    private String status;

    private String message;

    private Integer durationMs;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime gmtCreate;
}
