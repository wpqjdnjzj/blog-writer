package com.blogwriter.check;

/** 고른 단어가 글에 몇 번 쓰였는지입니다. */
public record KeywordUsage(String word, int count, int postLength) {

    private static final int TOO_MANY = 5;
    private static final int LENGTH_PER_USE = 300;

    public boolean isUnused() {
        return count == 0;
    }

    /** 긴 글에서는 같은 단어가 더 나와도 자연스러우므로 글 길이도 함께 봅니다. */
    public boolean isTooMany() {
        return count >= TOO_MANY && count * LENGTH_PER_USE > postLength;
    }
}
