package com.blogwriter.writing;

import com.blogwriter.form.Category;
import com.blogwriter.form.Memo;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/** 메모에 근거가 있는 단어만 추천합니다. 검색량 자료를 쓰지 않으므로 인기 순위는 아닙니다. */
public class KeywordSuggester {

    /** 가격의 쉼표(11,000원)는 나누지 않습니다. */
    private static final Pattern SEPARATOR = Pattern.compile(",(?!\\d{3})|[/·\\n]");
    private static final Pattern PRICE = Pattern.compile("\\d[\\d,.]*\\s*(?:만|천)?\\s*원.*$");

    private static final Map<String, Pattern> SITUATIONS = new LinkedHashMap<>();

    static {
        SITUATIONS.put("데이트", Pattern.compile("데이트"));
        SITUATIONS.put("혼밥", Pattern.compile("혼밥"));
        SITUATIONS.put("선물", Pattern.compile("선물"));
        SITUATIONS.put("회식", Pattern.compile("회식"));
        SITUATIONS.put("가족 모임", Pattern.compile("가족"));
        SITUATIONS.put("산책", Pattern.compile("산책"));
    }

    public List<Keyword> suggest(Memo memo) {
        if (!memo.has("name")) {
            return List.of();
        }
        Map<String, String> found = new LinkedHashMap<>();
        if (memo.category() == Category.CONTENT) {
            suggestContent(memo, found);
        } else {
            suggestPlace(memo, found);
        }
        return found.entrySet().stream().map(e -> new Keyword(e.getKey(), e.getValue())).toList();
    }

    private void suggestContent(Memo memo, Map<String, String> found) {
        String name = memo.get("name");
        found.putIfAbsent(name, "작품 이름");
        found.putIfAbsent(name + " 후기", "작품 이름");
        if (memo.has("side")) {
            found.putIfAbsent(name + " 줄거리", "메모에 줄거리가 있음");
        }
        if (memo.has("main")) {
            found.putIfAbsent(name + " 출연진", "메모에 출연진이 있음");
        }
    }

    private void suggestPlace(Memo memo, Map<String, String> found) {
        String name = memo.get("name");
        String text = memo.text();
        List<String> areas = split(memo.get("area"));
        for (String area : areas) {
            memo.category().getSearchWords().forEach(word -> found.putIfAbsent(area + " " + word, "지역 + 업종"));
            split(memo.get("main")).forEach(main -> {
                found.putIfAbsent(area + " " + main, "지역 + 대표 항목");
                if (memo.category() == Category.RESTAURANT) {
                    found.putIfAbsent(area + " " + main + " 맛집", "지역 + 대표 항목 + 업종");
                }
            });
            found.putIfAbsent(area + " " + name, "지역 + 이름");
        }
        found.putIfAbsent(name, "이름");
        found.putIfAbsent(name + " 후기", "이름");
        if (memo.has("price") || memo.has("priceList")) {
            found.putIfAbsent(name + " 가격", "메모에 가격이 있음");
        }
        if (Pattern.compile("웨이팅|대기|기다[렸리]").matcher(memo.get("tip")).find()) {
            found.putIfAbsent(name + " 웨이팅", "메모에 대기 정보가 있음");
        }
        if (memo.has("parking") || memo.has("freeParking") || text.contains("주차")) {
            found.putIfAbsent(name + " 주차", "메모에 주차 정보가 있음");
        }
        if (text.contains("예약")) {
            found.putIfAbsent(name + " 예약", "메모에 예약 정보가 있음");
        }
        SITUATIONS.forEach((word, pattern) -> {
            if (!areas.isEmpty() && pattern.matcher(text).find()) {
                found.putIfAbsent(areas.get(0) + " " + word, "메모에 상황이 있음");
            }
        });
    }

    private static List<String> split(String text) {
        return Arrays.stream(SEPARATOR.split(text))
                .map(part -> PRICE.matcher(part).replaceFirst("").strip())
                .filter(part -> !part.isEmpty())
                .limit(2)
                .toList();
    }
}
