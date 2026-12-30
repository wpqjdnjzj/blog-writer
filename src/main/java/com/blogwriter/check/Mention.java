package com.blogwriter.check;

import java.util.Set;

/**
 * 글에서 찾은 숫자 표현입니다.
 * keys는 표기가 달라도 뜻이 같으면 같아지는 값입니다. 예: "1만 2천원"과 "12,000원"은 모두 "money:12000"입니다.
 */
public record Mention(int start, int end, String text, Set<String> keys) {
}
