package com.calendar.cn.core.service;

import com.calendar.cn.common.model.Rule;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 规则提取服务
 * 对应 Python: get_rules + get_normal_rules + get_patch_rules
 */
@Slf4j
@Service
public class RuleExtractService {

    /**
     * 普通规则正则：一、元旦：1月1日放假...
     */
    private static final Pattern NORMAL_RULE_PATTERN = Pattern.compile(
            "[一二三四五六七八九十]、(.+?)：(.+)"
    );

    /**
     * 补丁规则 - 提取节日名：...2023年春节假期安排...
     */
    private static final Pattern PATCH_NAME_PATTERN = Pattern.compile(
            ".*\\d+年([^和、]{2,})(?:假期|放假).*安排"
    );

    /**
     * 补丁规则 - 提取描述：一、1月21日至27日放假调休...
     */
    private static final Pattern PATCH_DESC_PATTERN = Pattern.compile(
            "^[一二三四五六七八九十]、(.+)$"
    );

    /**
     * 检查描述中是否包含日期
     */
    private static final Pattern DATE_CHECK_PATTERN = Pattern.compile(
            ".*\\d+月\\d+日.*"
    );

    /**
     * 从公文文本中提取规则
     * 对应 Python: get_rules
     *
     * @param paperContent 公文正文文本
     * @return 规则列表
     */
    public List<Rule> extractRules(String paperContent) {
        // 按行分割，去重（保持原始顺序）
        String[] rawLines = paperContent.split("\n");
        List<String> lines = new ArrayList<>();
        Set<String> seen = new LinkedHashSet<>();
        for (String line : rawLines) {
            line = line.trim();
            if (!line.isEmpty() && seen.add(line)) {
                lines.add(line);
            }
        }

        List<Rule> rules = new ArrayList<>();
        rules.addAll(extractNormalRules(lines));
        rules.addAll(extractPatchRules(lines));

        if (rules.isEmpty()) {
            throw new UnsupportedOperationException("No rules found in paper content");
        }

        return rules;
    }

    /**
     * 提取普通规则
     * 对应 Python: get_normal_rules
     */
    private List<Rule> extractNormalRules(List<String> lines) {
        List<Rule> rules = new ArrayList<>();
        for (String line : lines) {
            Matcher matcher = NORMAL_RULE_PATTERN.matcher(line);
            if (matcher.matches()) {
                rules.add(new Rule(matcher.group(1), matcher.group(2)));
            }
        }
        return rules;
    }

    /**
     * 提取补丁规则（某些年份会有补充通知）
     * 对应 Python: get_patch_rules
     */
    private List<Rule> extractPatchRules(List<String> lines) {
        List<Rule> rules = new ArrayList<>();
        String name = null;

        for (String line : lines) {
            // 第一轮：尝试提取节日名称
            Matcher nameMatcher = PATCH_NAME_PATTERN.matcher(line);
            if (nameMatcher.matches()) {
                name = nameMatcher.group(1);
            }
            if (name == null) {
                continue;
            }

            // 第二轮：提取含日期的描述
            Matcher descMatcher = PATCH_DESC_PATTERN.matcher(line);
            if (!descMatcher.matches()) {
                continue;
            }
            String description = descMatcher.group(1);
            if (DATE_CHECK_PATTERN.matcher(description).matches()) {
                rules.add(new Rule(name, description));
            }
        }

        return rules;
    }
}
