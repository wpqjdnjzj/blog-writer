package com.blogwriter.check;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.blogwriter.form.Category;
import com.blogwriter.form.Memo;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class PriceCheckerTest {

    private static final Map<String, String> MEMO = Map.of(
            "name", "온기국수",
            "main", "들기름 막국수",
            "price", "11,000원",
            "side", "메밀전 8,000원, 왕만두 6,000원",
            "priceList", "비빔국수 10,000원");

    private static List<Finding> check(String post, Map<String, String> memo) {
        return new FactChecker().check(post, Memo.of(Category.RESTAURANT, memo), List.of()).findings().stream()
                .filter(finding -> finding.id().startsWith("price:"))
                .toList();
    }

    /** 찾은 항목을 "글의 메뉴=글의 가격" 모양으로 바꿉니다. */
    private static String found(String post, Map<String, String> memo) {
        return String.join(" ", check(post, memo).stream()
                .map(finding -> finding.label() + "=" + String.join("+", finding.words())).toList());
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
        "들기름 막국수는 8,000원이에요. | 들기름 막국수=8,000원",
        "들기름막국수(8천원) | 들기름 막국수=8천원",
        "막국수 한 그릇에 8,000원이에요. | 들기름 막국수=8,000원",
        "들기름 막국수 8,000원, 메밀전 11,000원 | 들기름 막국수=8,000원 메밀전=11,000원",
        "막국수와 메밀전은 각각 8,000원, 11,000원이에요. | 들기름 막국수=8,000원 메밀전=11,000원",
        "들기름 막국수와 잘 어울리는 메밀전은 11,000원이에요. | 메밀전=11,000원",
        "막국수는 8,000원이고 메밀전은 바삭했어요. | 들기름 막국수=8,000원",
        "11,000원짜리 메밀전과 8,000원짜리 막국수 | 메밀전=11,000원 들기름 막국수=8,000원",
        "비빔국수는 6,000원, 왕만두는 만 원이에요. | 비빔국수=6,000원 왕만두=만 원"
    })
    void 다른_메뉴의_가격이면_찾는다(String post, String expected) {
        assertEquals(expected, found(post, MEMO));
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "들기름 막국수는 11,000원, 메밀전은 8,000원이에요.",
        "막국수와 메밀전은 각각 1만 1천원, 8,000원이에요.",
        "11,000원짜리 막국수와 8,000원짜리 메밀전",
        "막국수를 먹고 8,000원에 메밀전을 추가했어요.",
        "막국수도 좋지만 8,000원인 메밀전이 더 좋았어요.",
        "온기국수의 메밀전은 8,000원이에요.",
        "막국수 11,000원에 메밀전 8,000원을 더했어요.",
        "비빔국수는 만 원, 왕만두는 6천원이에요.",
        "막국수와 메밀전을 시켰어요. 8,000원과 11,000원이에요.",
        "가격은 8,000원부터 11,000원까지예요."
    })
    void 짝이_맞거나_어느_메뉴인지_모르면_넘어간다(String post) {
        assertEquals("", found(post, MEMO));
    }

    @Test
    void 이름이_앞_문장이나_소제목에_있어도_짝짓는다() {
        String post = "■ 들기름 막국수%n향이 진해요. 가격은 %s이에요.%n%n■ 메밀전%n바삭해요. %s이에요.";
        assertEquals("들기름 막국수=8,000원 메밀전=11,000원", found(post.formatted("8,000원", "11,000원"), MEMO));
        assertEquals("", found(post.formatted("11,000원", "8,000원"), MEMO));
        assertEquals("", found("메밀전도 시켰어요. 막국수만 먹기 아쉬웠거든요. 가격은 8,000원이에요.", MEMO));
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
        "막국수, 메밀전 | 11,000원, 8,000원 | ''",
        "막국수, 메밀전 | 메밀전 8,000원 / 막국수 11,000원 | ''",
        "막국수 11,000원, 메밀전 8,000원 | '' | ''",
        "막국수 | 11000 | 메밀전 8000",
        "막국수 | 11,000원 (곱빼기 13,000원) | 메밀전(8,000원)",
        "막국수 | 11,000원 | 감자전, 메밀전 각 8,000원",
        "막국수 | 11,000원 | 메밀전은 8,000원"
    })
    void 메모에_적는_방식이_달라도_읽는다(String main, String price, String side) {
        Map<String, String> memo = Map.of("main", main, "price", price, "side", side);
        assertEquals("", found("막국수는 11,000원, 메밀전은 8,000원이에요.", memo));
        assertEquals("막국수=8,000원 메밀전=11,000원", found("막국수는 8,000원, 메밀전은 11,000원이에요.", memo));
    }

    @Test
    void 메모에서_짝을_알_수_없으면_넘어간다() {
        Map<String, String> memo = Map.of("main", "막국수, 메밀전, 만두", "price", "11,000원, 8,000원");
        assertEquals("", found("막국수는 8,000원, 메밀전은 11,000원이에요.", memo));
        assertEquals("", found("막국수는 9,000원, 메밀전은 9,000원", Map.of("main", "막국수", "price", "9,000원", "side", "메밀전 9,000원")));
    }

    @Test
    void 이름_뒤에_설명을_붙인_메모도_읽는다() {
        Map<String, String> memo = Map.of("main", "막국수 세트", "price", "29000", "side", "메밀전 8,000원",
                "priceList", "왕만두 바삭하고 쫄깃한 군만두입니다. 6,000원, 감자 옹심이 국물이 진해요 9,000원");
        String menu = "■ 주문한 메뉴\n막국수 세트 29,000원\n메밀전 8,000원\n\n다른 메뉴도 적어 볼게요.\n%s 6,000원\n(바삭해요)\n%s 9,000원";
        assertEquals("", found(menu.formatted("왕만두", "감자 옹심이"), memo));
        assertEquals(2, check(menu.formatted("감자 옹심이", "왕만두"), memo).size());
    }

    @Test
    void 메모에_없는_이름으로_적은_목록은_앞의_메뉴와_짝짓지_않는다() {
        String menu = "■ 주문한 메뉴\n들기름 막국수 11,000원\n\n%s";
        assertEquals("", found(menu.formatted("찐만두 6,000원\n· 찐만두(6,000원)"), MEMO));
        assertEquals("들기름 막국수=6,000원", found(menu.formatted("가격 6,000원"), MEMO));
        assertEquals("들기름 막국수=6,000원", found("막국수를 먹었어요. 진했어요. 6,000원", MEMO));
    }

    @Test
    void 같은_오류는_하나로_묶고_원래_메뉴를_알려_준다() {
        List<Finding> findings = check("막국수는 8,000원이에요. 다시 말해 막국수는 8천원!", MEMO);
        assertEquals(1, findings.size());
        assertEquals(List.of("8,000원", "8천원"), findings.get(0).words());
        assertEquals(2, findings.get(0).spans().size());
        assertEquals("글에서는 '들기름 막국수'의 가격이지만, 메모에서는 '메밀전'의 가격입니다.", findings.get(0).reason());
    }
}
