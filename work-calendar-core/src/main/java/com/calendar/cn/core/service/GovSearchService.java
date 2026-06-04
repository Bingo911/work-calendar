package com.calendar.cn.core.service;

import com.calendar.cn.common.constant.HolidayConstants;
import com.calendar.cn.common.dto.GovSearchResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 国务院搜索 API 客户端
 * 对应 Python: fetch.py _get_paper_urls + get_paper_urls
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class GovSearchService {

    private final RestTemplate restTemplate;

    @Value("${holiday.search.base-url:" + HolidayConstants.SEARCH_BASE_URL + "}")
    private String searchBaseUrl;

    @Value("${holiday.search.retry-times:3}")
    private int retryTimes;

    /**
     * 分页搜索获取公文URL列表
     * 对应 Python: _get_paper_urls
     */
    public List<String> searchPaperUrls(int year) {
        List<String> urls = new ArrayList<>();
        int pageIndex = 0;
        boolean hasNextPage = true;

        while (hasNextPage) {
            String url = UriComponentsBuilder.fromHttpUrl(searchBaseUrl)
                    .queryParam("t", "zhengcelibrary_gw")
                    .queryParam("p", pageIndex)
                    .queryParam("n", 5)
                    .queryParam("q", "假期 " + year)
                    .queryParam("pcodeJiguan", "国办发明电")
                    .queryParam("puborg", "国务院办公厅")
                    .queryParam("filetype", "通知")
                    .queryParam("sort", "pubtime")
                    .toUriString();

            GovSearchResponse response = fetchWithRetry(url, year, pageIndex);
            if (response == null) {
                break;
            }

            if (response.getCode() == 1001) {
                // 无匹配结果
                log.info("No search results for year {}, page {}", year, pageIndex);
                return urls;
            }

            if (response.getCode() != 200) {
                throw new RuntimeException("Search API returned error: code=" + response.getCode()
                        + ", msg=" + response.getMsg());
            }

            GovSearchResponse.SearchVO searchVO = response.getSearchVO();
            if (searchVO == null || searchVO.getListVO() == null) {
                break;
            }

            for (GovSearchResponse.ListVOItem item : searchVO.getListVO()) {
                if (item.getTitle() != null && item.getTitle().contains(String.valueOf(year))) {
                    urls.add(item.getUrl());
                }
            }

            pageIndex++;
            hasNextPage = searchVO.getTotalpage() != null && pageIndex < searchVO.getTotalpage();
        }

        return urls;
    }

    /**
     * 获取过滤后的公文URL列表
     * 对应 Python: get_paper_urls
     */
    public List<String> getFilteredPaperUrls(int year) {
        // 搜索并排除
        List<String> urls = searchPaperUrls(year).stream()
                .filter(u -> !HolidayConstants.PAPER_EXCLUDE.contains(u))
                .collect(Collectors.toList());

        // 追加额外URL
        List<String> includeUrls = HolidayConstants.PAPER_INCLUDE.get(year);
        if (includeUrls != null) {
            urls.addAll(includeUrls);
        }

        // 排序
        Collections.sort(urls);

        // 当前年份或过去年份没有找到任何URL时报错
        if (urls.isEmpty() && LocalDate.now().getYear() >= year) {
            throw new RuntimeException("Could not find papers for " + year);
        }

        return urls;
    }

    private GovSearchResponse fetchWithRetry(String url, int year, int pageIndex) {
        Exception lastException = null;
        for (int i = 0; i < retryTimes; i++) {
            try {
                ResponseEntity<GovSearchResponse> response =
                        restTemplate.getForEntity(url, GovSearchResponse.class);
                return response.getBody();
            } catch (Exception e) {
                lastException = e;
                log.warn("Search API request failed for year {} page {}, attempt {}/{}: {}",
                        year, pageIndex, i + 1, retryTimes, e.getMessage());
            }
        }
        log.error("Search API request failed after {} retries for year {} page {}",
                retryTimes, year, pageIndex, lastException);
        return null;
    }
}
