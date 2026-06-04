package com.calendar.cn.core;

import com.calendar.cn.common.model.DayResult;
import com.calendar.cn.core.service.DescriptionParseService;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 描述解析服务测试
 * 移植自 Python: description_parsing_cases.json (35个测试用例)
 */
class DescriptionParseServiceTest {

    static Stream<Arguments> parsingCases() {
        return Stream.of(
                // 2025 元旦
                Arguments.of(2025,
                        "1月1日（周三）放假1天，不调休。",
                        list(day("2025-01-01", true))),

                // 2019 元旦（跨年）
                Arguments.of(2019,
                        "2018年12月30日至2019年1月1日放假调休，共3天。2018年12月29日（星期六）上班。",
                        list(day("2018-12-30", true), day("2018-12-31", true),
                                day("2019-01-01", true), day("2018-12-29", false))),

                // 2019 春节
                Arguments.of(2019,
                        "2月4日至10日放假调休，共7天。2月2日（星期六）、2月3日（星期日）上班。",
                        list(day("2019-02-04", true), day("2019-02-05", true),
                                day("2019-02-06", true), day("2019-02-07", true),
                                day("2019-02-08", true), day("2019-02-09", true),
                                day("2019-02-10", true),
                                day("2019-02-02", false), day("2019-02-03", false))),

                // 2019 清明
                Arguments.of(2019,
                        "4月5日放假，与周末连休。",
                        list(day("2019-04-05", true))),

                // 2019 劳动节
                Arguments.of(2019,
                        "5月1日放假。",
                        list(day("2019-05-01", true))),

                // 2019 端午
                Arguments.of(2019,
                        "6月7日放假，与周末连休。",
                        list(day("2019-06-07", true))),

                // 2019 中秋
                Arguments.of(2019,
                        "9月13日放假，与周末连休。",
                        list(day("2019-09-13", true))),

                // 2019 国庆
                Arguments.of(2019,
                        "10月1日至7日放假调休，共7天。9月29日（星期日）、10月12日（星期六）上班。",
                        list(day("2019-10-01", true), day("2019-10-02", true),
                                day("2019-10-03", true), day("2019-10-04", true),
                                day("2019-10-05", true), day("2019-10-06", true),
                                day("2019-10-07", true),
                                day("2019-09-29", false), day("2019-10-12", false))),

                // 2018 元旦
                Arguments.of(2018,
                        "1月1日放假，与周末连休。",
                        list(day("2018-01-01", true))),

                // 2018 春节
                Arguments.of(2018,
                        "2月15日至21日放假调休，共7天。2月11日（星期日）、2月24日（星期六）上班。",
                        list(day("2018-02-15", true), day("2018-02-16", true),
                                day("2018-02-17", true), day("2018-02-18", true),
                                day("2018-02-19", true), day("2018-02-20", true),
                                day("2018-02-21", true),
                                day("2018-02-11", false), day("2018-02-24", false))),

                // 2018 清明
                Arguments.of(2018,
                        "4月5日至7日放假调休，共3天。4月8日（星期日）上班。",
                        list(day("2018-04-05", true), day("2018-04-06", true),
                                day("2018-04-07", true), day("2018-04-08", false))),

                // 2018 劳动节
                Arguments.of(2018,
                        "4月29日至5月1日放假调休，共3天。4月28日（星期六）上班。",
                        list(day("2018-04-29", true), day("2018-04-30", true),
                                day("2018-05-01", true), day("2018-04-28", false))),

                // 2018 端午
                Arguments.of(2018,
                        "6月18日放假，与周末连休。",
                        list(day("2018-06-18", true))),

                // 2018 中秋
                Arguments.of(2018,
                        "9月24日放假，与周末连休。",
                        list(day("2018-09-24", true))),

                // 2018 国庆
                Arguments.of(2018,
                        "10月1日至7日放假调休，共7天。9月29日（星期六）、9月30日（星期日）上班。",
                        list(day("2018-10-01", true), day("2018-10-02", true),
                                day("2018-10-03", true), day("2018-10-04", true),
                                day("2018-10-05", true), day("2018-10-06", true),
                                day("2018-10-07", true),
                                day("2018-09-29", false), day("2018-09-30", false))),

                // 2016 元旦
                Arguments.of(2016,
                        "1月1日放假，与周末连休。",
                        list(day("2016-01-01", true))),

                // 2016 春节
                Arguments.of(2016,
                        "2月7日至13日放假调休，共7天。2月6日（星期六）、2月14日（星期日）上班。",
                        list(day("2016-02-07", true), day("2016-02-08", true),
                                day("2016-02-09", true), day("2016-02-10", true),
                                day("2016-02-11", true), day("2016-02-12", true),
                                day("2016-02-13", true),
                                day("2016-02-06", false), day("2016-02-14", false))),

                // 2016 清明
                Arguments.of(2016,
                        "4月4日放假，与周末连休。",
                        list(day("2016-04-04", true))),

                // 2016 劳动节（补休）
                Arguments.of(2016,
                        "5月1日放假，5月2日（星期一）补休。",
                        list(day("2016-05-01", true), day("2016-05-02", true))),

                // 2016 端午
                Arguments.of(2016,
                        "6月9日至11日放假调休，共3天。6月12日（星期日）上班。",
                        list(day("2016-06-09", true), day("2016-06-10", true),
                                day("2016-06-11", true), day("2016-06-12", false))),

                // 2016 中秋
                Arguments.of(2016,
                        "9月15日至17日放假调休，共3天。9月18日（星期日）上班。",
                        list(day("2016-09-15", true), day("2016-09-16", true),
                                day("2016-09-17", true), day("2016-09-18", false))),

                // 2016 国庆
                Arguments.of(2016,
                        "10月1日至7日放假调休，共7天。10月8日（星期六）、10月9日（星期日）上班。",
                        list(day("2016-10-01", true), day("2016-10-02", true),
                                day("2016-10-03", true), day("2016-10-04", true),
                                day("2016-10-05", true), day("2016-10-06", true),
                                day("2016-10-07", true),
                                day("2016-10-08", false), day("2016-10-09", false))),

                // 2016 劳动节（重复测试）
                Arguments.of(2016,
                        "5月1日放假，5月2日（星期一）补休。",
                        list(day("2016-05-01", true), day("2016-05-02", true))),

                // 2014 元旦
                Arguments.of(2014,
                        "1月1日放假1天。",
                        list(day("2014-01-01", true))),

                // 2014 春节
                Arguments.of(2014,
                        "1月31日至2月6日放假调休，共7天。1月26日（星期日）、2月8日（星期六）上班。",
                        list(day("2014-01-31", true), day("2014-02-01", true),
                                day("2014-02-02", true), day("2014-02-03", true),
                                day("2014-02-04", true), day("2014-02-05", true),
                                day("2014-02-06", true),
                                day("2014-01-26", false), day("2014-02-08", false))),

                // 2014 清明（补休）
                Arguments.of(2014,
                        "4月5日放假，4月7日（星期一）补休。",
                        list(day("2014-04-05", true), day("2014-04-07", true))),

                // 2014 劳动节
                Arguments.of(2014,
                        "5月1日至3日放假调休，共3天。5月4日（星期日）上班。",
                        list(day("2014-05-01", true), day("2014-05-02", true),
                                day("2014-05-03", true), day("2014-05-04", false))),

                // 2014 端午
                Arguments.of(2014,
                        "6月2日放假，与周末连休。",
                        list(day("2014-06-02", true))),

                // 2014 中秋
                Arguments.of(2014,
                        "9月8日放假，与周末连休。",
                        list(day("2014-09-08", true))),

                // 2014 国庆
                Arguments.of(2014,
                        "10月1日至7日放假调休，共7天。9月28日（星期日）、10月11日（星期六）上班。",
                        list(day("2014-10-01", true), day("2014-10-02", true),
                                day("2014-10-03", true), day("2014-10-04", true),
                                day("2014-10-05", true), day("2014-10-06", true),
                                day("2014-10-07", true),
                                day("2014-09-28", false), day("2014-10-11", false))),

                // 2013 元旦（半角括号）
                Arguments.of(2013,
                        "1月1日至3日放假调休，共3天。1月5日(星期六)、1月6日(星期日)上班。",
                        list(day("2013-01-01", true), day("2013-01-02", true),
                                day("2013-01-03", true),
                                day("2013-01-05", false), day("2013-01-06", false))),

                // 2013 春节
                Arguments.of(2013,
                        "2月9日至15日放假调休，共7天。2月16日(星期六)、2月17日(星期日)上班。",
                        list(day("2013-02-09", true), day("2013-02-10", true),
                                day("2013-02-11", true), day("2013-02-12", true),
                                day("2013-02-13", true), day("2013-02-14", true),
                                day("2013-02-15", true),
                                day("2013-02-16", false), day("2013-02-17", false))),

                // 2013 清明
                Arguments.of(2013,
                        "4月4日至6日放假调休，共3天。4月7日(星期日)上班。",
                        list(day("2013-04-04", true), day("2013-04-05", true),
                                day("2013-04-06", true), day("2013-04-07", false))),

                // 2013 劳动节
                Arguments.of(2013,
                        "4月29日至5月1日放假调休，共3天。4月27日(星期六)、4月28日(星期日)上班。",
                        list(day("2013-04-29", true), day("2013-04-30", true),
                                day("2013-05-01", true),
                                day("2013-04-27", false), day("2013-04-28", false))),

                // 2013 端午
                Arguments.of(2013,
                        "6月10日至12日放假调休，共3天。6月8日(星期六)、6月9日(星期日)上班。",
                        list(day("2013-06-10", true), day("2013-06-11", true),
                                day("2013-06-12", true),
                                day("2013-06-08", false), day("2013-06-09", false))),

                // 2013 中秋
                Arguments.of(2013,
                        "9月19日至21日放假调休，共3天。9月22日(星期日)上班。",
                        list(day("2013-09-19", true), day("2013-09-20", true),
                                day("2013-09-21", true), day("2013-09-22", false))),

                // 2013 国庆
                Arguments.of(2013,
                        "10月1日至7日放假调休，共7天。9月29日(星期日)、10月12日(星期六)上班。",
                        list(day("2013-10-01", true), day("2013-10-02", true),
                                day("2013-10-03", true), day("2013-10-04", true),
                                day("2013-10-05", true), day("2013-10-06", true),
                                day("2013-10-07", true),
                                day("2013-09-29", false), day("2013-10-12", false))),

                // 2011 春节
                Arguments.of(2011,
                        "2月2日（农历除夕）至8日放假调休，共7天。1月30日（星期日）、2月12日（星期六）上班。",
                        list(day("2011-02-02", true), day("2011-02-03", true),
                                day("2011-02-04", true), day("2011-02-05", true),
                                day("2011-02-06", true), day("2011-02-07", true),
                                day("2011-02-08", true),
                                day("2011-01-30", false), day("2011-02-12", false))),

                // 2008 元旦（跨年+调至）
                Arguments.of(2008,
                        "2007年12月30日—2008年1月1日放假，共3天。其中，1月1日（星期二）为法定节假日，12月30日（星期日）为公休日，12月29日（星期六）公休日调至12月31日（星期一），12月29日（星期六）上班。",
                        list(day("2007-12-30", true), day("2007-12-31", true),
                                day("2008-01-01", true), day("2007-12-29", false))),

                // 2008 春节（复杂描述+调至）
                Arguments.of(2008,
                        "2月6日—12日（农历除夕至正月初六）放假，共7天。其中，2月6日（除夕）、2月7日（春节）、2月8日（正月初二）为法定节假日，2月9日（星期六）、2月10日（星期日）照常公休，2月2日（星期六）、2月3日（星期日）两个公休日调至2月11日（星期一）、2月12日（星期二），2月2日（星期六）、2月3日（星期日）上班。",
                        list(day("2008-02-06", true), day("2008-02-07", true),
                                day("2008-02-08", true), day("2008-02-09", true),
                                day("2008-02-10", true), day("2008-02-11", true),
                                day("2008-02-12", true),
                                day("2008-02-02", false), day("2008-02-03", false))),

                // 2008 清明
                Arguments.of(2008,
                        "4月4日—6日放假，共3天。其中，4月4日（清明节）为法定节假日，4月5日（星期六）、4月6日（星期日）照常公休。",
                        list(day("2008-04-04", true), day("2008-04-05", true),
                                day("2008-04-06", true))),

                // 2008 劳动节（调至）
                Arguments.of(2008,
                        "5月1日—3日放假，共3天。其中，5月1日为法定节假日，5月3日（星期六）为公休日，5月4日（星期日）公休日调至5月2日（星期五），5月4日（星期日）上班。",
                        list(day("2008-05-01", true), day("2008-05-02", true),
                                day("2008-05-03", true), day("2008-05-04", false))),

                // 2008 端午（调至）
                Arguments.of(2008,
                        "6月7日—9日放假，共3天。其中，6月7日（星期六）照常公休，6月8日（农历五月初五，端午节）为法定节假日，6月8日（星期日）公休日调至6月9日（星期一）。",
                        list(day("2008-06-07", true), day("2008-06-08", true),
                                day("2008-06-09", true))),

                // 2008 中秋（调至）
                Arguments.of(2008,
                        "9月13日—15日放假，共3天。其中，9月13日（星期六）为公休日，9月14日（农历八月十五，中秋节）为法定节假日，9月14日（星期日）公休日调至9月15日（星期一）。",
                        list(day("2008-09-13", true), day("2008-09-14", true),
                                day("2008-09-15", true))),

                // 2008 国庆（调至）
                Arguments.of(2008,
                        "9月29日—10月5日放假，共7天。其中，10月1日、2日、3日为法定节假日，9月27日（星期六）、9月28日（星期日）两个公休日调至9月29日（星期一）、30日（星期二），10月4日（星期六）、5日（星期日）照常公休。",
                        list(day("2008-09-29", true), day("2008-09-30", true),
                                day("2008-10-01", true), day("2008-10-02", true),
                                day("2008-10-03", true), day("2008-10-04", true),
                                day("2008-10-05", true),
                                day("2008-09-27", false), day("2008-09-28", false))),

                // 2007 元旦（跨年+调至）
                Arguments.of(2007,
                        "1月1日—3日放假，共3天。其中1月1日为法定假日，将2006年12月30日（星期六)、31日（星期日）两个公休日分别调至2007年1月2日、3日，2006年12月30日（星期六)、31日（星期日）上班。",
                        list(day("2007-01-01", true), day("2007-01-02", true),
                                day("2007-01-03", true),
                                day("2006-12-30", false), day("2006-12-31", false))),

                // 2007 春节（调至）
                Arguments.of(2007,
                        "2月18日—24日（即农历大年初一至初七）放假，共7天。其中18日、19日、20日为法定假日，将17日（星期六)、18日（星期日)、25日（星期日）三个公休日分别调至21日（星期三)、22日（星期四)、23日（星期五)；24日（星期六）照常公休，17日、25日上班。",
                        list(day("2007-02-18", true), day("2007-02-19", true),
                                day("2007-02-20", true), day("2007-02-21", true),
                                day("2007-02-22", true), day("2007-02-23", true),
                                day("2007-02-24", true),
                                day("2007-02-17", false), day("2007-02-25", false))),

                // 2007 劳动节（调至）
                Arguments.of(2007,
                        "5月1日—7日放假，共7天。其中，1日、2日、3日为法定假日，将4月28日（星期六)、29日（星期日）两个公休日调至5月4日（星期五)、7日（星期一)；5月5日（星期六)、6日（星期日）照常公休，4月28日、29日上班。",
                        list(day("2007-05-01", true), day("2007-05-02", true),
                                day("2007-05-03", true), day("2007-05-04", true),
                                day("2007-05-05", true), day("2007-05-06", true),
                                day("2007-05-07", true),
                                day("2007-04-28", false), day("2007-04-29", false))),

                // 2007 国庆（调至）
                Arguments.of(2007,
                        "10月1日—7日放假，共7天。其中，1日、2日、3日为法定假日，将9月29日（星期六)、30日（星期日）两个公休日调至10月4日（星期四)、5日（星期五)；10月6日（星期六)、7日（星期日）照常公休，9月29日、30日上班。",
                        list(day("2007-10-01", true), day("2007-10-02", true),
                                day("2007-10-03", true), day("2007-10-04", true),
                                day("2007-10-05", true), day("2007-10-06", true),
                                day("2007-10-07", true),
                                day("2007-09-29", false), day("2007-09-30", false)))
        );
    }

    @ParameterizedTest(name = "year={0}, desc={1}")
    @MethodSource("parsingCases")
    void testParseDescription(int year, String description, List<ExpectedDay> expected) {
        DescriptionParseService service = new DescriptionParseService(description, year);
        List<DayResult> actual = service.parse();

        // 排序后比较
        List<DayResult> sortedActual = new ArrayList<>(actual);
        sortedActual.sort(Comparator.comparing(DayResult::getDate));

        List<ExpectedDay> sortedExpected = new ArrayList<>(expected);
        sortedExpected.sort(Comparator.comparing(e -> e.date));

        assertEquals(sortedExpected.size(), sortedActual.size(),
                "Size mismatch for: " + description);

        for (int i = 0; i < sortedExpected.size(); i++) {
            ExpectedDay exp = sortedExpected.get(i);
            DayResult act = sortedActual.get(i);
            assertEquals(exp.date, act.getDate(),
                    "Date mismatch at index " + i + " for: " + description);
            assertEquals(exp.isOffDay, act.isOffDay(),
                    "isOffDay mismatch at index " + i + " for: " + description);
        }
    }

    // ===== 辅助方法 =====

    static ExpectedDay day(String dateStr, boolean isOffDay) {
        return new ExpectedDay(LocalDate.parse(dateStr), isOffDay);
    }

    @SafeVarargs
    static List<ExpectedDay> list(ExpectedDay... days) {
        List<ExpectedDay> result = new ArrayList<>();
        for (ExpectedDay d : days) {
            result.add(d);
        }
        return result;
    }

    static class ExpectedDay {
        final LocalDate date;
        final boolean isOffDay;

        ExpectedDay(LocalDate date, boolean isOffDay) {
            this.date = date;
            this.isOffDay = isOffDay;
        }
    }
}
