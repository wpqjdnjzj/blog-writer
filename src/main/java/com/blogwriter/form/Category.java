package com.blogwriter.form;

import java.util.List;

/** 글의 종류입니다. summary는 첫 화면의 소개, searchWords는 지역 이름과 조합할 추천 단어, outline은 도입부 다음에 쓸 본문의 순서입니다. */
public enum Category {

    RESTAURANT("맛집", "대표 메뉴, 곁들인 메뉴", List.of("맛집", "맛집 추천"),
            List.of("예약·방문 정보와 기대한 점", "매장 분위기", "주문한 메뉴와 가격 목록", "기본으로 나온 음식",
                    "대표 메뉴 후기", "맛있게 먹은 방법", "곁들인 메뉴 후기", "총평")),
    CAFE("카페", "음료와 디저트, 함께 주문한 것", List.of("카페", "카페 추천"),
            List.of("방문 정보와 기대한 점", "매장 분위기", "주문한 메뉴와 가격 목록", "음료와 디저트 후기",
                    "맛있게 먹은 방법", "함께 주문한 것 후기", "총평")),
    PLACE("여행지", "둘러본 곳, 함께 즐긴 것", List.of("가볼 만한 곳", "여행"),
            List.of("찾아간 이유와 기대한 점", "요금과 이용 정보", "전체 분위기", "둘러본 곳 후기", "함께 즐긴 것 후기", "총평")),
    LODGING("숙소", "객실, 부대시설", List.of("숙소", "숙소 추천"),
            List.of("예약한 이유와 입실 정보", "숙소 분위기", "객실 후기", "부대시설 후기", "총평")),
    BEAUTY("뷰티", "시술 과정과 결과, 추가로 받은 관리", List.of("뷰티샵"),
            List.of("찾아간 이유와 예약 정보", "매장 분위기", "시술 과정과 결과", "추가로 받은 관리", "총평")),
    CONTENT("영화·드라마·책", "감상, 줄거리", List.of(),
            List.of("작품 소개", "감상", "줄거리", "눈여겨볼 점", "총평"));

    private final String label;
    private final String summary;
    private final List<String> searchWords;
    private final List<String> outline;

    Category(String label, String summary, List<String> searchWords, List<String> outline) {
        this.label = label;
        this.summary = summary;
        this.searchWords = searchWords;
        this.outline = outline;
    }

    public String getLabel() {
        return label;
    }

    public String getSummary() {
        return summary;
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
