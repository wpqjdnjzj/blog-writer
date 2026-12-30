package com.blogwriter.writing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.blogwriter.form.Category;
import com.blogwriter.form.Memo;
import com.blogwriter.form.Mood;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class PromptBuilderTest {

    private final PromptBuilder builder = new PromptBuilder();
    private final Memo memo = Memo.of(Category.RESTAURANT, Map.of("name", "온기국수", "area", "연남동", "review", "면이 쫄깃해요"));

    @Test
    void 적은_내용은_넣고_비운_칸은_언급하지_말라고_한다() {
        String prompt = builder.writing(memo, Mood.PLAIN, "", List.of());
        assertTrue(prompt.contains("- 가게 이름: 온기국수\n- 지역: 연남동\n- 대표 메뉴를 먹어 본 느낌: 면이 쫄깃해요"), prompt);
        String rule = prompt.lines().filter(line -> line.contains("언급하지 마")).findFirst().orElseThrow();
        assertTrue(rule.contains("주차 안내") && rule.contains("곁들인 메뉴를 먹어 본 느낌"), rule);
        assertFalse(rule.contains("대표 메뉴를 먹어 본 느낌"), rule);
    }

    @Test
    void 위치_정보를_적었을_때만_자리를_남기라고_한다() {
        Memo info = Memo.of(Category.RESTAURANT, Map.of("name", "온기국수", "area", "연남동", "phone", "02-000-0000"));
        assertTrue(builder.writing(info, Mood.PLAIN, "", List.of()).contains("\n2. [위치 정보]\n3. 예약·방문 정보와 기대한 점\n"));
        for (Mood mood : Mood.values()) {
            assertFalse(builder.writing(memo, mood, "", List.of()).contains("[위치 정보]"));
        }
    }

    @Test
    void 여기서_만든_지시문과_AI가_쓴_글을_구분한다() {
        String post = "제목: 온기국수\n\n안녕하세요!\n\n[위치 정보]\n\n■ 막국수\n쫄깃해요.";
        assertFalse(PromptBuilder.isPrompt(post));
        assertTrue(PromptBuilder.isPrompt(builder.writing(memo, Mood.PLAIN, "", List.of())));
        assertTrue(PromptBuilder.isPrompt(builder.ending(post, Mood.PLAIN, List.of())));
        assertTrue(PromptBuilder.isPrompt("재확인해 줘\n" + builder.recheck(memo, post)));
    }

    @Test
    void 분위기와_닉네임과_단어를_넣는다() {
        String prompt = builder.writing(memo, Mood.CALM, "하루", List.of("연남동 맛집", "연남동 국수"));
        assertTrue(prompt.contains(Mood.CALM.getTone() + " " + Mood.CALM.getEmoji()) && prompt.contains("\"하루\"") && prompt.contains("연남동 맛집, 연남동 국수"));
        assertFalse(builder.writing(memo, Mood.CALM, "", List.of()).contains("자연스럽게 넣을 단어"));
    }

    @Test
    void 메모에_퍼센트_기호가_있어도_그대로_넣는다() {
        Memo percent = Memo.of(Category.RESTAURANT, Map.of("name", "온기국수", "area", "연남동", "review", "만족도 100%s"));
        assertTrue(builder.writing(percent, Mood.PLAIN, "50%d", List.of("100%")).contains("만족도 100%s"));
    }

    @Test
    void 메모가_적으면_짧은_글을_많으면_긴_글을_요청한다() {
        assertEquals("300~500자", builder.targetLength(memo));
        assertEquals("900~1,200자",
                builder.targetLength(Memo.of(Category.RESTAURANT, Map.of("review", "가".repeat(300)))));
        assertEquals("6,000~8,000자",
                builder.targetLength(Memo.of(Category.RESTAURANT, Map.of("review", "가 ".repeat(1_500), "tip", "나".repeat(500)))));
        assertEquals("300~500자",
                builder.targetLength(Memo.of(Category.RESTAURANT, Map.of("parking", "가".repeat(600)))));
    }
}
