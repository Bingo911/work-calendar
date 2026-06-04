package com.calendar.cn.core.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.stereotype.Service;

/**
 * 公文网页抓取服务
 * 对应 Python: fetch.py get_paper
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PaperFetchService {

    /**
     * 抓取公文页面并提取正文文本
     * 对应 Python: get_paper
     *
     * @param url 公文URL
     * @return 提取的纯文本内容
     */
    public String fetchPaperContent(String url) {
        try {
            Document doc = Jsoup.connect(url)
                    .userAgent("Mozilla/5.0")
                    .timeout(30000)
                    .get();

            Element container = doc.getElementById("UCAP-CONTENT");
            if (container == null) {
                throw new RuntimeException("Can not get paper container from url: " + url);
            }

            // 将 <br/> 替换为 </p><p>，和 Python 逻辑一致
            String containerHtml = container.html().replace("<br/>", "</p><p>");
            Document parsed = Jsoup.parseBodyFragment(containerHtml);
            Elements paragraphs = parsed.select("p");

            StringBuilder sb = new StringBuilder();
            for (Element p : paragraphs) {
                String text = p.text().trim();
                if (!text.isEmpty()) {
                    if (sb.length() > 0) {
                        sb.append("\n");
                    }
                    sb.append(text);
                }
            }

            String result = sb.toString();
            if (result.isEmpty()) {
                throw new RuntimeException("Can not get paper content from url: " + url);
            }

            return result;
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("Failed to fetch paper from url: " + url, e);
        }
    }
}
