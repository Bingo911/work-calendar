package com.calendar.cn.common.constant;

import com.calendar.cn.common.model.DayResult;

import java.time.LocalDate;
import java.util.*;

/**
 * 节假日相关常量
 */
public class HolidayConstants {

    public static final String SEARCH_BASE_URL = "https://sousuo.www.gov.cn/search-gov/data";

    /**
     * 需要排除的公文URL
     */
    public static final List<String> PAPER_EXCLUDE = Arrays.asList(
            "http://www.gov.cn/zhengce/zhengceku/2014-09/29/content_9102.htm",
            "http://www.gov.cn/zhengce/zhengceku/2015-02/09/content_9466.htm"
    );

    /**
     * 年份额外需要包含的公文URL
     */
    public static final Map<Integer, List<String>> PAPER_INCLUDE;

    static {
        Map<Integer, List<String>> map = new HashMap<>();
        map.put(2015, Collections.singletonList(
                "http://www.gov.cn/zhengce/zhengceku/2015-05/13/content_9742.htm"
        ));
        PAPER_INCLUDE = Collections.unmodifiableMap(map);
    }

    /**
     * 预解析的公文：某些特殊公文无法通过正则自动解析，需要硬编码数据
     */
    public static final Map<String, List<DayResult>> PRE_PARSED_PAPERS;

    static {
        Map<String, List<DayResult>> map = new HashMap<>();

        // 2015年：抗战胜利70周年纪念日
        map.put("http://www.gov.cn/zhengce/zhengceku/2015-05/13/content_9742.htm",
                Arrays.asList(
                        new DayResult(LocalDate.of(2015, 9, 3), true),
                        new DayResult(LocalDate.of(2015, 9, 4), true),
                        new DayResult(LocalDate.of(2015, 9, 5), true),
                        new DayResult(LocalDate.of(2015, 9, 6), false)
                ));

        // 2020年：春节延期（COVID-19）
        map.put("http://www.gov.cn/zhengce/zhengceku/2020-01/27/content_5472352.htm",
                Arrays.asList(
                        new DayResult(LocalDate.of(2020, 1, 31), true),
                        new DayResult(LocalDate.of(2020, 2, 1), true),
                        new DayResult(LocalDate.of(2020, 2, 2), true),
                        new DayResult(LocalDate.of(2020, 2, 3), false)
                ));

        PRE_PARSED_PAPERS = Collections.unmodifiableMap(map);
    }

    private HolidayConstants() {
    }
}
