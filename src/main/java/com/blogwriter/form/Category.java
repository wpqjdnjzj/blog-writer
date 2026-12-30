package com.blogwriter.form;

import java.util.List;

/** 글의 종류입니다. searchWords는 지역 이름과 조합할 추천 단어, outline은 글의 순서입니다. */
public enum Category {

    RESTAURANT("맛집", List.of("맛집", "맛집 추천"),
            List.of("찾아간 이유", "대표 메뉴", "곁들인 메뉴", "공간과 이용 정보", "총평과 기본 정보")),
    CAFE("카페", List.of("카페", "카페 추천"),
            List.of("찾아간 이유", "음료와 디저트", "함께 주문한 것", "공간과 이용 정보", "총평과 기본 정보")),
    PLACE("여행지", List.of("가볼 만한 곳", "여행"),
            List.of("찾아간 이유", "둘러본 곳", "함께 즐긴 것", "이용 정보", "총평과 기본 정보")),
    LODGING("숙소", List.of("숙소", "숙소 추천"),
            List.of("예약한 이유", "객실", "부대시설", "분위기와 이용 정보", "총평과 기본 정보")),
    BEAUTY("뷰티", List.of("뷰티샵"),
            List.of("찾아간 이유", "시술 과정과 결과", "추가로 받은 관리", "매장과 예약 정보", "총평과 기본 정보")),
    CONTENT("영화·드라마·책", List.of(),
            List.of("작품 소개", "감상", "줄거리", "눈여겨볼 점", "총평"));

    private final String label;
    private final List<String> searchWords;
    private final List<String> outline;

    Category(String label, List<String> searchWords, List<String> outline) {
        this.label = label;
        this.searchWords = searchWords;
        this.outline = outline;
    }

    public String getLabel() {
        return label;
    }

    public List<String> getSearchWords() {
        return searchWords;
    }

    public List<String> getOutline() {
        return outline;
    }

    /** 이름이 맞는 카테고리가 없으면 null을 돌려줍니다. */
    public static Category from(String name) {
        for (Category category : values()) {
            if (category.name().equalsIgnoreCase(name)) {
                return category;
            }
        }
        return null;
    }
}
