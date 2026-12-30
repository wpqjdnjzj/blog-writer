package com.blogwriter.writing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.blogwriter.form.Mood;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class EndingTest {

    private static final String BODY = "안녕하세요!\n\n■ 막국수를 맛있게 먹는 꿀팁\n김치를 올려요.";
    private static final String ENDING = "■ 제가 직접 가보고 알게 된 꿀팁 💡\n예약하세요.\n\n■ 3줄 결론\n1. 좋아요.";

    @Test
    void 글_끝에_붙이고_다시_쓰면_바꾼다() {
        String post = Ending.attach(BODY, ENDING);
        assertEquals(BODY + "\n\n" + ENDING, post);
        assertEquals(BODY, Ending.bodyOf(post));
        assertEquals(BODY + "\n\n■ 3줄 결론\n1. 가까워요.", Ending.attach(post, "■ 3줄 결론\n1. 가까워요."));
        assertTrue(Ending.isIn(post));
        assertFalse(Ending.isIn(BODY), "본문의 다른 꿀팁은 마무리가 아닙니다.");
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "물론이죠! 마무리예요.\n\n## 제가 직접 가 보고 알게 된 꿀팁 💡\n예약하세요.",
        "**제가 직접 가보고 알게 된 꿀팁 💡**\n예약하세요.",
        "✨ ■ 제가 직접 가보고 알게 된 꿀팁 💡🔥\n예약하세요.",
        "💡 자주 물어볼 것 같은 질문 (FAQ)\nQ. 멀어요?"
    })
    void 제목_모양이_달라도_찾고_앞에_붙은_말은_뺀다(String answer) {
        String post = Ending.attach(BODY, answer);
        assertEquals(BODY, Ending.bodyOf(post));
        assertFalse(post.contains("물론이죠"));
    }

    @Test
    void 이모지는_정해_둔_제목에만_남긴다() {
        String answer = "✨ **제가 직접 가 보고 알게 된 꿀팁** 🔥\n🚗 주차는 무료예요 👨‍👩‍👧 ㅎㅎ\n🍖\n\n■ 자주 물어볼 것 같은 질문 (FAQ) 🔎\n"
                + "Q. 24시간이에요? 🇰🇷❤️\nA. 네!👍🏻 #1 메뉴는 막국수™\n\n■ 3줄 결론 ✨\n1. 좋아요… 😍";
        assertEquals(BODY + "\n\n■ 제가 직접 가보고 알게 된 꿀팁 💡\n주차는 무료예요 ㅎㅎ\n\n■ 자주 물어볼 것 같은 질문 (FAQ) 🔎\n"
                + "Q. 24시간이에요?\nA. 네! #1 메뉴는 막국수™\n\n■ 3줄 결론\n1. 좋아요…", Ending.attach(BODY, answer));
        assertTrue(Ending.attach("맛있어요 🍜", "3줄 결론\n1. 좋아요.").startsWith("맛있어요 🍜\n"), "본문의 이모지는 그대로 둡니다.");
    }

    @Test
    void 지시문에는_본문과_아직_쓰지_않은_단어만_넣는다() {
        String prompt = new PromptBuilder().ending(BODY, Mood.MINE, List.of("막국수", "연남동 맛집"));
        assertTrue(prompt.endsWith("[본문]\n" + BODY) && prompt.contains(Mood.MINE.getTone()), prompt);
        assertFalse(prompt.contains(Mood.MINE.getEmoji()), "마무리에는 이모지를 쓰지 않습니다.");
        assertTrue(prompt.contains("\n연남동 맛집\n") && !prompt.contains("막국수, "), prompt);
        assertTrue(prompt.contains(Ending.TIPS) && prompt.contains(Ending.FAQ) && prompt.contains(Ending.SUMMARY));
        assertFalse(new PromptBuilder().ending(BODY, Mood.MINE, List.of("막국수")).contains("[자연스럽게 넣을 단어]"));
    }
}
