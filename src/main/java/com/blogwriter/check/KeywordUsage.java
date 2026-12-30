package com.blogwriter.check;

/** 고른 단어가 글에 몇 번 쓰였는지입니다. */
public record KeywordUsage(String word, int count) {

    private static final int TOO_MANY = 5;

    public boolean isUnused() {
        return count == 0;
    }

    public boolean isTooMany() {
        return count >= TOO_MANY;
    }
}
