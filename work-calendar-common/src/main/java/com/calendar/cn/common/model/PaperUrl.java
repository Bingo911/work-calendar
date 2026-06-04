package com.calendar.cn.common.model;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 公文URL实体
 */
@Data
@TableName("paper_url")
public class PaperUrl {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Integer year;

    private String url;

    private Boolean isPreParsed;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime gmtCreate;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime gmtModified;
}
