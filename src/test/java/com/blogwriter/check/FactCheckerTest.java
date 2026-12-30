package com.blogwriter.check;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.blogwriter.form.Category;
import com.blogwriter.form.Memo;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class FactCheckerTest {

    private final FactChecker checker = new FactChecker();

    private CheckResult check(String post, Map<String, String> values, String... keywords) {
        return checker.check(post, Memo.of(Category.RESTAURANT, values), List.of(keywords));
    }

    private List<String> labels(String post, Map<String, String> values, String... keywords) {
        return check(post, values, keywords).findings().stream().map(Finding::label).toList();
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
        "12,000원 | 1만 2천원이에요",
        "12000원 | 1만 2,000원",
        "1만2천원 | 12,000원",
        "3500 | 3,500원이에요",
        "3.5만원 | 35,000원",
        "10,000원 | 딱 만 원이에요"
    })
    void 표기가_달라도_같은_금액이면_넘어간다(String memo, String post) {
        assertEquals(List.of(), labels(post, Map.of("price", memo)));
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
        "9,000원 | 9,500원이에요 | 9,500원",
        "9,000원 | 딱 만 원이에요 | 만 원"
    })
    void 금액이_다르면_찾는다(String memo, String post, String found) {
        assertEquals(List.of(found), labels(post, Map.of("price", memo)));
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
        "오전 11시 30분부터 저녁 8시까지",
        "11시 반부터 오후 8시까지",
        "11:30~20:00"
    })
    void 표기가_달라도_같은_시각이면_넘어간다(String post) {
        assertEquals(List.of(), labels(post, Map.of("hours", "11:30~20:00")));
    }

    @Test
    void 오전과_오후가_바뀌면_찾는다() {
        assertEquals(List.of("오전 8시"), labels("오전 8시까지", Map.of("hours", "11:30~20:00")));
        assertEquals(List.of(), labels("밤 12시까지", Map.of("hours", "18:00~24:00")));
    }

    @Test
    void 숫자가_같아도_단위가_다르면_찾는다() {
        assertEquals(List.of("8번"), labels("8번 출구 앞", Map.of("directions", "역에서 8분")));
        assertEquals(List.of(), labels("걸어서 8분", Map.of("directions", "역에서 8분")));
    }

    @Test
    void 전화번호가_다르면_찾고_빠진_정보로도_알린다() {
        CheckResult result = check("문의는 02-123-4568", Map.of("phone", "02-123-4567"));
        assertEquals(List.of("02-123-4568"), result.findings().stream().map(Finding::label).toList());
        assertEquals(List.of(new MissingInfo("전화번호", "02-123-4567")), result.missing());
    }

    @Test
    void 메모에_없는_주제를_찾고_고른_단어에_있으면_넘어간다() {
        assertEquals(List.of("주차", "직원·친절"), labels("주차도 되고 직원분도 친절해요", Map.of()));
        assertEquals(List.of(), labels("주차는 어려워요", Map.of("directions", "주차 불가")));
        assertEquals(List.of(), labels("혼밥하기 좋아요", Map.of(), "연남동 혼밥"));
    }

    @Test
    void 비슷하게_생긴_다른_말은_찾지_않는다() {
        assertEquals(List.of(), labels(
                "아이스 라떼 리뷰, 분위기에 기대기 좋은 블룸, 원두 향, 원하는 맛, 준비가 오래 걸리지 않고 눈이 내 얼굴처럼 동그래요, 땅콩이 든든한 친구가 되어 줘요",
                Map.of()));
    }

    @Test
    void 조사가_달라도_같은_날씨면_넘어간다() {
        assertEquals(List.of(), labels("비가 오는 날이었다", Map.of("reason", "비 오는 날 방문")));
        assertEquals(List.of("날씨"), labels("비가 오는 날이었다", Map.of()));
    }

    @Test
    void 글_조각을_이으면_원래_글이_되고_찾은_곳만_표시한다() {
        String post = "강변이라 뷰가 좋고 (만 원) 정도, 주차도 돼요";
        CheckResult result = check(post, Map.of());
        assertEquals(post, String.join("", result.getSegments().stream().map(Segment::text).toList()));
        assertEquals(List.of("뷰가", "만 원", "주차"),
                result.getSegments().stream().filter(Segment::marked).map(Segment::text).toList());
        assertEquals(List.of("전망", "만 원"),
                result.without(Set.of("topic:주차")).findings().stream().map(Finding::label).toList());
    }

    @Test
    void 메모에_적은_이름과_메뉴가_글에_없으면_알린다() {
        assertEquals(List.of("가게 이름", "메뉴 이름"),
                check("맛있었어요", Map.of("name", "온기국수", "main", "막국수, 메밀전")).missing().stream()
                        .map(MissingInfo::label).toList());
        assertEquals(List.of(), check("온기 국수의 막국수와 메밀전", Map.of("name", "온기국수", "main", "막국수, 메밀전")).missing());
    }

    @Test
    void 고른_단어가_쓰인_횟수를_센다() {
        List<KeywordUsage> usages = check("연남동 맛집 ".repeat(5), Map.of(), "연남동 맛집", "연남동 국수").keywords();
        assertTrue(usages.get(0).isTooMany() && usages.get(1).isUnused());
        assertTrue(!check("연남동 맛집 ".repeat(5) + "가".repeat(1500), Map.of(), "연남동 맛집").keywords().get(0).isTooMany());
    }

    @Test
    void 순서와_제목에_쓴_숫자는_읽지_않는다() {
        assertEquals(List.of(), labels("3줄 결론\n1. 맛있어요.\n2) 넓어요.\n3️⃣ 가까워요.\nQ1. 어때요?", Map.of()));
        assertEquals(List.of("3명"), labels("1. 3명이 갔어요.", Map.of()));
        assertEquals(List.of("1.5"), labels("1.5배 맛있어요".replace("배", ""), Map.of()));
    }

    @Test
    void 원을_빼고_적은_가격도_메모와_비교한다() {
        Map<String, String> memo = Map.of("main", "막국수", "price", "11,000원", "side", "메밀전 8,000원");
        assertEquals(List.of(), labels("막국수 11,000\n메밀전 8,000", memo));
        assertEquals(List.of("막국수", "메밀전"), labels("막국수 8,000\n메밀전 11,000", memo));
        assertEquals(List.of("12,000"), labels("막국수 12,000", memo));
    }

    @Test
    void 메모에_원을_빼고_적은_가격은_빠진_정보로_알리지_않는다() {
        Map<String, String> memo = Map.of("price", "29000");
        assertEquals(List.of(), check("세트는 29,000원이에요.", memo).missing());
        assertEquals(1, check("세트는 28,000원이에요.", memo).missing().size());
    }

    @Test
    void 아주_큰_숫자나_빈_글에도_멈추지_않는다() {
        assertEquals(1, check("9".repeat(400) + "원", Map.of()).findings().size());
        assertEquals(0, check("", Map.of()).findings().size());
        check("99:99 1.2.3 3.만 ,,, 원 만 천", Map.of("price", "원 1.2.3"));
    }
}
