package com.example.jobsearch.crawler.jobkorea;

import java.util.List;

public record JobKoreaJobPosting(
        String recruitId,
        String companyName,
        String title,
        String detailUrl,
        List<String> conditions,
        String summary,
        String registeredAt,
        String deadline
) {
}
