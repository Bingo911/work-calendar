package com.calendar.cn.common.dto;

import lombok.Data;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 鍋囨湡瑙ｆ瀽璇锋眰
 */
@Data
public class ParseRequest {

    @NotBlank(message = "URL涓嶈兘涓虹┖")
    private String url;

    @NotNull(message = "骞翠唤涓嶈兘涓虹┖")
    @Min(value = 2000, message = "骞翠唤涓嶈兘灏忎簬2000")
    @Max(value = 2100, message = "骞翠唤涓嶈兘澶т簬2100")
    private Integer year;
}
