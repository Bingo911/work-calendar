package com.holiday.cn.common.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

/**
 * 国务院搜索接口响应 DTO
 */
@Data
public class GovSearchResponse {

    private Integer code;
    private String msg;
    private SearchVO searchVO;

    @Data
    public static class SearchVO {
        private Integer totalCount;
        private Integer totalpage;
        private Integer currentPage;
        private Integer pageSize;
        private List<ListVOItem> listVO;
    }

    @Data
    public static class ListVOItem {
        private String title;
        private String url;
        private String pcode;
        private String pubtimeStr;
        private String summary;
    }
}
