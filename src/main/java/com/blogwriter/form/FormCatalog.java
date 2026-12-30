package com.blogwriter.form;

import static java.util.Map.entry;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.IntStream;

/** 카테고리별 입력 칸을 정합니다. 맛집을 기본으로 두고, 다른 카테고리는 다른 부분만 바꿉니다. */
public final class FormCatalog {

    private record Text(String label, String placeholder) {
    }

    private static final String INFO = "위치 및 주차정보";

    private static final List<FormSection> BASE = List.of(
            new FormSection("시작", List.of(
                    required("name", "가게 이름", "예: 온기국수"),
                    required("area", "지역", "예: 연남동"),
                    full("reason", "찾아간 이유", "예: 근처에 볼일이 있어 점심을 먹으러 갔어요"))),
            new FormSection(INFO, "적은 그대로 글의 도입부 다음에 들어갑니다. 비운 항목은 빠집니다.", List.of(
                    full("address", "주소", "예: 서울 마포구 ○○로 10, 1층"),
                    longer("directions", "찾아오시는 길", "예: 홍대입구역 3번 출구에서 걸어서 8분"),
                    longer("hours", "영업시간",
                            "예: 11:00~20:30, 월요일 휴무\n네이버에서 복사한 요일별 시간을 붙여넣으면 짧게 정리합니다."),
                    half("phone", "전화번호", "예: 02-000-0000"),
                    half("freeParking", "무료주차", "예: 불가"),
                    longer("parking", "주차 안내", "예: 매장 주차장이 없어 근처 공영주차장을 이용해야 해요"),
                    full("link", "블로그", "예: https://blog.naver.com/아이디"))),
            new FormSection("대표 메뉴", List.of(
                    half("main", "메뉴 이름", "예: 들기름 막국수"),
                    half("price", "가격", "예: 11,000원"),
                    longer("review", "대표 메뉴를 먹어 본 느낌", "예: 들기름 향이 진하고 면이 쫄깃했어요"),
                    full("feature", "모양이나 특징", "예: 김 가루가 듬뿍 올라가요"),
                    longer("combo", "맛있게 먹은 방법", "예: 열무김치를 올려 함께 먹으니 잘 어울렸어요"))),
            new FormSection("곁들인 메뉴", List.of(
                    longer("basic", "기본으로 나온 음식", "예: 따뜻한 육수와 열무김치가 먼저 나왔어요"),
                    full("side", "곁들인 메뉴와 가격", "예: 메밀전 8,000원, 왕만두 6,000원"),
                    longer("sideReview", "곁들인 메뉴를 먹어 본 느낌", "예: 가장자리가 바삭했어요"))),
            new FormSection("공간과 이용 정보", List.of(
                    longer("space", "공간 분위기", "예: 창가 자리가 넓고 조용해요"),
                    longer("tip", "예약·대기 정보", "예: 예약은 받지 않고, 토요일 12시에 20분 기다렸어요"),
                    full("priceList", "다른 메뉴와 가격대", "예: 비빔국수 10,000원"))),
            new FormSection("마무리", List.of(
                    half("revisit", "다시 갈 생각", "예: 여름에 또 가고 싶어요"),
                    half("recommend", "추천하고 싶은 사람", "예: 담백한 국수를 좋아하는 분"))));

    private static final Map<Category, List<String>> TITLES = Map.of(
            Category.CAFE, List.of("시작", INFO, "음료와 디저트", "함께 주문한 것", "공간과 이용 정보", "마무리"),
            Category.PLACE, List.of("시작", INFO, "둘러본 곳", "함께 즐긴 것", "이용 정보", "마무리"),
            Category.LODGING, List.of("시작", INFO, "객실", "부대시설", "분위기와 이용 정보", "마무리"),
            Category.BEAUTY, List.of("시작", INFO, "받은 시술", "추가로 받은 관리", "매장과 예약 정보", "마무리"),
            Category.CONTENT, List.of("작품", INFO, "감상", "줄거리", "눈여겨볼 점", "마무리"));

    private static final Map<Category, Map<String, Text>> TEXTS = Map.of(
            Category.CAFE, Map.of(
                    "name", new Text("카페 이름", "예: 카페 느린오후"),
                    "main", new Text("음료나 디저트 이름", "예: 밤 라떼"),
                    "price", new Text("가격", "예: 6,500원"),
                    "review", new Text("먹어 본 느낌", "예: 단맛이 은은하고 끝맛이 고소했어요"),
                    "feature", new Text("모양이나 특징", "예: 밤 조각이 올라가요"),
                    "side", new Text("함께 주문한 것과 가격", "예: 소금빵 3,800원"),
                    "sideReview", new Text("함께 주문한 것의 느낌", "예: 겉이 바삭했어요"),
                    "recommend", new Text("추천하고 싶은 사람", "예: 조용히 책 읽을 곳을 찾는 분")),
            Category.PLACE, Map.ofEntries(
                    entry("name", new Text("장소 이름", "예: 솔바람 수목원")),
                    entry("area", new Text("지역", "예: 강릉")),
                    entry("reason", new Text("찾아간 이유", "예: 바다 근처에서 걷고 싶었어요")),
                    entry("main", new Text("가장 기억에 남는 곳", "예: 소나무 산책길")),
                    entry("price", new Text("입장료", "예: 어른 5,000원")),
                    entry("review", new Text("둘러본 느낌", "예: 길이 평평해서 걷기 편했어요")),
                    entry("feature", new Text("눈에 띈 특징", "예: 길 끝에서 바다가 보여요")),
                    entry("side", new Text("체험이나 먹거리와 가격", "예: 족욕 체험 7,000원")),
                    entry("sideReview", new Text("체험이나 먹거리 느낌", "예: 발이 가벼워졌어요")),
                    entry("space", new Text("전체 분위기", "예: 한적하고 그늘이 많아요")),
                    entry("priceList", new Text("다른 요금", "예: 어린이 3,000원")),
                    entry("recommend", new Text("추천하고 싶은 사람", "예: 천천히 걷는 여행을 좋아하는 분")),
                    entry("hours", new Text("운영시간", "예: 09:00~18:00, 월요일 휴무"))),
            Category.LODGING, Map.ofEntries(
                    entry("name", new Text("숙소 이름", "예: 물결스테이")),
                    entry("area", new Text("지역", "예: 속초")),
                    entry("reason", new Text("예약한 이유", "예: 해변까지 걸어갈 수 있어서 골랐어요")),
                    entry("main", new Text("객실 이름", "예: 오션 더블룸")),
                    entry("price", new Text("숙박 요금", "예: 1박 120,000원")),
                    entry("review", new Text("묵어 본 느낌", "예: 침구가 뽀송하고 조용했어요")),
                    entry("feature", new Text("객실 특징", "예: 창이 커서 아침에 밝아요")),
                    entry("side", new Text("이용한 시설과 가격", "예: 조식 15,000원")),
                    entry("sideReview", new Text("시설을 이용한 느낌", "예: 따뜻한 빵이 맛있었어요")),
                    entry("space", new Text("숙소 분위기", "예: 로비가 아담하고 깔끔해요")),
                    entry("tip", new Text("예약·입실 정보", "예: 2주 전에 예약했어요")),
                    entry("priceList", new Text("다른 객실과 요금", "예: 트윈룸 130,000원")),
                    entry("recommend", new Text("추천하고 싶은 사람", "예: 조용한 숙소를 찾는 분")),
                    entry("hours", new Text("입실·퇴실 시간", "예: 입실 15:00, 퇴실 11:00"))),
            Category.BEAUTY, Map.ofEntries(
                    entry("name", new Text("매장 이름", "예: 헤어 온")),
                    entry("area", new Text("지역", "예: 성수동")),
                    entry("reason", new Text("찾아간 이유", "예: 계절이 바뀌어서 머리를 다듬고 싶었어요")),
                    entry("main", new Text("받은 시술", "예: 레이어드 컷")),
                    entry("price", new Text("가격", "예: 35,000원")),
                    entry("review", new Text("과정과 결과", "예: 손질하기 편해졌어요")),
                    entry("feature", new Text("스타일 특징", "예: 끝이 가벼워 보여요")),
                    entry("side", new Text("추가 관리와 가격", "예: 두피 관리 20,000원")),
                    entry("sideReview", new Text("추가 관리를 받아 본 느낌", "예: 두피가 시원했어요")),
                    entry("space", new Text("매장 분위기", "예: 좌석 사이가 넓어요")),
                    entry("tip", new Text("예약 정보", "예: 이틀 전에 예약했어요")),
                    entry("priceList", new Text("다른 시술과 가격대", "예: 염색 80,000원부터")),
                    entry("recommend", new Text("추천하고 싶은 사람", "예: 손질이 쉬운 머리를 원하는 분"))),
            Category.CONTENT, Map.of(
                    "name", new Text("작품 이름", "예: 작품 제목"),
                    "area", new Text("볼 수 있는 곳", "예: 극장, OTT 이름, 서점"),
                    "reason", new Text("보게 된 이유", "예: 원작을 재미있게 읽었어요"),
                    "main", new Text("출연진·지은이", "예: 배우나 작가 이름"),
                    "review", new Text("감상", "예: 대사가 담백해서 좋았어요"),
                    "feature", new Text("기억에 남는 장면", "예: 마지막 기차역 장면"),
                    "side", new Text("줄거리", "예: 고향에 돌아온 주인공의 이야기"),
                    "space", new Text("눈여겨볼 점", "예: 계절이 바뀌는 연출"),
                    "revisit", new Text("다시 볼 생각", "예: 한 번 더 보고 싶어요"),
                    "recommend", new Text("추천하고 싶은 사람", "예: 잔잔한 이야기를 좋아하는 분")));

    private static final Map<Category, Set<String>> HIDDEN = Map.of(
            Category.CAFE, Set.of("basic"),
            Category.PLACE, Set.of("basic", "combo"),
            Category.LODGING, Set.of("basic", "combo"),
            Category.BEAUTY, Set.of("basic", "combo"),
            Category.CONTENT,
            Set.of("basic", "combo", "price", "sideReview", "tip", "priceList",
                    "address", "directions", "hours", "phone", "freeParking", "parking", "link"));

    private FormCatalog() {
    }

    public static List<FormSection> sectionsOf(Category category) {
        List<String> titles = TITLES.get(category);
        Map<String, Text> texts = TEXTS.getOrDefault(category, Map.of());
        Set<String> hidden = HIDDEN.getOrDefault(category, Set.of());
        return IntStream.range(0, BASE.size()).mapToObj(i -> {
            FormSection section = BASE.get(i);
            List<FormField> fields = section.fields().stream()
                    .filter(field -> !hidden.contains(field.id()))
                    .map(field -> {
                        Text text = texts.get(field.id());
                        return text == null ? field : field.withText(text.label(), text.placeholder());
                    })
                    .toList();
            return new FormSection(titles == null ? section.title() : titles.get(i), section.note(), fields);
        }).filter(section -> !section.fields().isEmpty()).toList();
    }

    public static List<FormField> fieldsOf(Category category) {
        return sectionsOf(category).stream().flatMap(section -> section.fields().stream()).toList();
    }

    private static FormField required(String id, String label, String placeholder) {
        return new FormField(id, label, placeholder, "half", true);
    }

    private static FormField half(String id, String label, String placeholder) {
        return new FormField(id, label, placeholder, "half", false);
    }

    private static FormField full(String id, String label, String placeholder) {
        return new FormField(id, label, placeholder, "full", false);
    }

    private static FormField longer(String id, String label, String placeholder) {
        return new FormField(id, label, placeholder, "long", false);
    }
}
