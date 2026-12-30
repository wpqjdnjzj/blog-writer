package com.blogwriter.writing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.blogwriter.writing.StyledPost.Kind;
import com.blogwriter.writing.StyledPost.Line;
import java.util.List;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

class StyledPostTest {

    /** 중제목은 색과 함께 "[#색] 제목", 굵은 줄은 "*줄*", 빈 줄은 "" 로 적습니다. */
    private static String styled(String body) {
        return StyledPost.of(body).lines().stream().map(line -> switch (line.kind()) {
            case HEADING -> "[" + line.color() + "] " + line.text();
            case BOLD -> "*" + line.text() + "*";
            case TEXT, BLANK -> line.text();
        }).collect(Collectors.joining("\n"));
    }

    @Test
    void 중제목은_표시를_떼고_바로_아래에_글을_붙인다() {
        assertEquals("안녕하세요!\n\n반가워요.\n\n\n[] 막국수 후기 🍜\n쫄깃해요.\n고소해요.",
                styled("안녕하세요!\n\n반가워요.\n\n■ 막국수 후기 🍜\n\n쫄깃해요.\n고소해요."));
    }

    @Test
    void 질문만_굵게_하고_질문과_답을_붙여_쓴다() {
        assertEquals("[#fff593] 자주 물어볼 것 같은 질문 (FAQ) 🔎\n*Q. 메밀을 못 먹어도*\n*괜찮을까요?*\nA. 네!\n온면도 있어요.\n*Q. 예약되나요?*\nA. 돼요.",
                styled("■ " + Ending.FAQ + "\n\nQ. 메밀을 못 먹어도\n괜찮을까요?\n\nA. 네!\n온면도 있어요.\n\nQ. 예약되나요?\nA. 돼요."));
    }

    @Test
    void 결론은_번호마다_한_줄로_잇는다() {
        assertEquals("[#9bdfff] 3줄 결론 ✨\n1. 면이 쫄깃하고, 국물도 좋아요.\n2. 조용해요.\n3. 또 갈래요!",
                styled("■ 3줄 결론 ✨\n\n1. 면이 쫄깃하고,\n국물도 좋아요.\n\n2. 조용해요.\n3. 또 갈래요!"));
        assertEquals("[#9bdfff] 3줄 결론\n면이 쫄깃해요.\n조용해요.", styled("3줄 결론\n면이 쫄깃해요.\n조용해요."));
    }

    @Test
    void 꿀팁은_문단_사이를_띄운다() {
        assertEquals("[#ffc8c8] " + Ending.TIPS + "\n겨자를 넣어 보세요.\n\n일찍 가세요.",
                styled("■ " + Ending.TIPS + "\n\n겨자를 넣어 보세요.\n\n일찍 가세요."));
    }

    @Test
    void 위치_안내는_항목_이름만_굵게_한다() {
        assertEquals("[] 온기국수 위치 및 주차정보\n*📍주소*\n연남동 10\n*🅿️주차 안내*\n없어요.\n\n\n[] 막국수\n📍 표시가 붙은 본문",
                styled("온기국수 위치 및 주차정보\n\n📍주소\n연남동 10\n🅿️주차 안내\n없어요.\n\n■ 막국수\n📍 표시가 붙은 본문"));
    }

    @Test
    void 색은_마무리의_세_제목에만_칠한다() {
        List<String> colors = StyledPost.of("온기국수 위치 및 이용정보\n■ 나만의 꿀팁\n■ " + Ending.TIPS + "\n■ " + Ending.FAQ + "\n■ " + Ending.SUMMARY)
                .lines().stream().filter(line -> line.kind() == Kind.HEADING).map(Line::color).toList();
        assertEquals(List.of("", "", "#ffc8c8", "#fff593", "#9bdfff"), colors);
    }

    @Test
    void 강조_표시가_있어도_중제목과_질문과_번호를_알아본다() {
        assertEquals("[] 막국수\n{{정말}}\n{{쫄깃해요}}\n\n\n[#fff593] " + Ending.FAQ + "\n*{Q. 멀어요?}*\nA. {3분} 거리예요.\n\n\n[#9bdfff] 3줄 결론\n{1. 면이} 쫄깃해요.\n2. 좋아요.",
                styled("■ {막국수}\n{{정말\n쫄깃해요}}\n■ {{" + Ending.FAQ + "}}\n{Q. 멀어요?}\nA. {3분} 거리예요.\n■ {3줄 결론}\n{1. 면이}\n쫄깃해요.\n2. 좋아요."));
    }

    @Test
    void 빈_글이면_줄도_없다() {
        assertTrue(StyledPost.of("").lines().isEmpty());
    }
}
