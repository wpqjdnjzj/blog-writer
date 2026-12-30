package com.blogwriter.check;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

/** 사실 확인 결과입니다. */
public record CheckResult(String post, List<Finding> findings, List<MissingInfo> missing, List<KeywordUsage> keywords) {

    /** 사용자가 맞다고 확인한 항목을 뺍니다. */
    public CheckResult without(Set<String> confirmed) {
        List<Finding> open = findings.stream().filter(finding -> !confirmed.contains(finding.id())).toList();
        return new CheckResult(post, open, missing, keywords);
    }

    /** 공백을 뺀 글자 수입니다. */
    public int getLength() {
        return post.replaceAll("\\s", "").length();
    }

    public List<Segment> getSegments() {
        List<Span> spans = findings.stream()
                .flatMap(finding -> finding.spans().stream())
                .sorted(Comparator.comparingInt(Span::start))
                .toList();
        List<Segment> segments = new ArrayList<>();
        int at = 0;
        for (Span span : spans) {
            if (span.start() < at) {
                continue;
            }
            segments.add(new Segment(post.substring(at, span.start()), false));
            segments.add(new Segment(post.substring(span.start(), span.end()), true));
            at = span.end();
        }
        segments.add(new Segment(post.substring(at), false));
        return segments;
    }
}
