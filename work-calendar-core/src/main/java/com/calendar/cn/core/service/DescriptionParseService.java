package com.calendar.cn.core.service;

import com.calendar.cn.common.model.DayResult;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;

/**
 * 描述解析服务
 * 对应 Python: DescriptionParser
 *
 * 将节假日描述文本拆分为句子，逐句解析出日期和休息/工作状态
 */
@Slf4j
public class DescriptionParseService {

    private final String description;
    private final int year;
    private final DateExtractService dateExtractService;

    public DescriptionParseService(String description, int year) {
        this.description = description;
        this.year = year;
        this.dateExtractService = new DateExtractService();
    }

    /**
     * 解析描述文本，返回日期结果列表
     * 对应 Python: DescriptionParser.parse
     *
     * @return 日期结果列表
     */
    public List<DayResult> parse() {
        DateContextService context = new DateContextService(year);
        List<DayResult> results = new ArrayList<>();

        // 按"，。；"拆分句子
        String[] sentences = description.split("[，。；]");

        for (String sentence : sentences) {
            sentence = sentence.trim();
            if (sentence.isEmpty()) {
                continue;
            }
            SentenceParseService sentenceParser = new SentenceParseService(dateExtractService, context, sentence);
            results.addAll(sentenceParser.parse());
        }

        if (context.getDateHistory().isEmpty()) {
            throw new UnsupportedOperationException("Can not parse description: " + description);
        }

        return results;
    }
}
