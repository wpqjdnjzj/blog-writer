package com.blogwriter.check;

/** 메모에는 있는데 글에 없거나 다르게 적힌 정보입니다. */
public record MissingInfo(String label, String value) {
}
