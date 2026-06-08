package com.example.jobsearch.crawler.jobkorea;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public record JobKoreaSearchCondition(Map<String, List<String>> params) {

    public static JobKoreaSearchCondition defaultCondition() {
        return new JobKoreaSearchCondition(new LinkedHashMap<>())
                .withParam("menucode", "local")
                .withParam("localorder", "1")
                .withParam("page", "1");
    }

    public JobKoreaSearchCondition withParam(String name, String value) {
        if (value == null || value.isBlank()) {
            return this;
        }

        Map<String, List<String>> nextParams = copyParams();
        nextParams.computeIfAbsent(name, ignored -> new ArrayList<>()).add(value);
        return new JobKoreaSearchCondition(nextParams);
    }

    public JobKoreaSearchCondition withParams(String name, List<String> values) {
        JobKoreaSearchCondition condition = this;
        for (String value : values) {
            condition = condition.withParam(name, value);
        }
        return condition;
    }

    private Map<String, List<String>> copyParams() {
        Map<String, List<String>> copied = new LinkedHashMap<>();
        params.forEach((key, values) -> copied.put(key, new ArrayList<>(values)));
        return copied;
    }
}
