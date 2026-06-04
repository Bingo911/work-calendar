package com.holiday.cn.common.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 规则提取结果：节日名 + 描述
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Rule {
    private String name;
    private String description;
}
