package com.blogwriter.check;

/** 표시 여부가 같은 글 조각입니다. 화면에서 이어 붙이면 원래 글이 됩니다. */
public record Segment(String text, boolean marked) {
}
