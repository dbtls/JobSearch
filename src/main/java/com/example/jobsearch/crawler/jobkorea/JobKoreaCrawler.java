package com.example.jobsearch.crawler.jobkorea;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

@Component
public class JobKoreaCrawler {

    private static final String BASE_URL = "https://www.jobkorea.co.kr";
    private static final String JOB_LIST_URL = BASE_URL + "/recruit/joblist";
    private static final Pattern RECRUIT_ID_PATTERN = Pattern.compile("/Recruit/GI_Read/(\\d+)");

    public List<JobKoreaJobPosting> crawlFirstPage() throws IOException {
        return crawlJobList(JobKoreaSearchCondition.defaultCondition());
    }

    public List<JobKoreaJobPosting> crawlJobList(JobKoreaSearchCondition condition) throws IOException {
        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(JOB_LIST_URL);
        for (Map.Entry<String, List<String>> param : condition.params().entrySet()) {
            uriBuilder.queryParam(param.getKey(), param.getValue().toArray());
        }
        String url = uriBuilder.build().toUriString();

        Document document = Jsoup.connect(url)
                .userAgent("Mozilla/5.0 (compatible; jobsearch-study/0.1; +https://github.com)")
                .referrer(BASE_URL)
                .timeout(10_000)
                .get();

        List<JobKoreaJobPosting> postings = new ArrayList<>();
        for (Element row : document.select("div.tplJobList tbody tr.devloopArea")) {
            parseRow(row).ifPresent(postings::add);
        }
        return postings;
    }

    public Document fetchDetail(String detailUrl) throws IOException {
        String absoluteUrl = detailUrl.startsWith("http") ? detailUrl : BASE_URL + detailUrl;
        return Jsoup.connect(absoluteUrl)
                .userAgent("Mozilla/5.0 (compatible; jobsearch-study/0.1; +https://github.com)")
                .referrer(JOB_LIST_URL)
                .timeout(10_000)
                .get();
    }

    private java.util.Optional<JobKoreaJobPosting> parseRow(Element row) {
        Element titleLink = row.selectFirst("td.tplTit strong a[href*=/Recruit/GI_Read/]");
        Element companyLink = row.selectFirst("td.tplCo a");
        if (titleLink == null || companyLink == null) {
            return java.util.Optional.empty();
        }

        String detailPath = titleLink.attr("href");
        String detailUrl = BASE_URL + detailPath;
        String recruitId = extractRecruitId(detailPath);

        List<String> conditions = row.select("td.tplTit p.etc span.cell")
                .eachText()
                .stream()
                .map(String::trim)
                .filter(text -> !text.isBlank())
                .toList();

        String registeredAt = textOrEmpty(row.selectFirst("td.odd span.time"));
        String deadline = textOrEmpty(row.selectFirst("td.odd span.date"));

        return java.util.Optional.of(new JobKoreaJobPosting(
                recruitId,
                companyLink.text().trim(),
                titleLink.text().trim(),
                detailUrl,
                conditions,
                textOrEmpty(row.selectFirst("td.tplTit p.dsc")),
                registeredAt,
                deadline
        ));
    }

    private String extractRecruitId(String detailPath) {
        Matcher matcher = RECRUIT_ID_PATTERN.matcher(detailPath);
        return matcher.find() ? matcher.group(1) : "";
    }

    private String textOrEmpty(Element element) {
        return element == null ? "" : element.text().trim();
    }
}
