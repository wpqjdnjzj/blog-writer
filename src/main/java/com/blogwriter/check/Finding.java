package com.blogwriter.check;

import java.util.List;

/** 메모에서 근거를 찾지 못한 내용입니다. words는 글에 실제로 쓰인 표현입니다. */
public record Finding(String id, String label, String reason, List<String> words, List<Span> spans) {
}
