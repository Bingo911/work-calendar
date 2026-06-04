package com.calendar.cn.common.model;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 鑺傚亣鏃ユ槑缁嗗疄浣? */
@Data
@TableName("holiday_day")
public class HolidayDay {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Integer year;

    private String holidayName;

    private LocalDate holidayDate;

    private Boolean isOffDay;

    private String sourceUrl;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime gmtCreate;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime gmtModified;
}
