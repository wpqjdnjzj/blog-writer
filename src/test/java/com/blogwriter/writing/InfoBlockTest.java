package com.blogwriter.writing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.blogwriter.form.Category;
import com.blogwriter.form.Memo;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class InfoBlockTest {

    private static final InfoBlock INFO = new InfoBlock("안내");

    @Test
    void 적은_내용을_정해진_형식으로_옮긴다() {
        Memo memo = Memo.of(Category.RESTAURANT, Map.of(
                "name", "온기국수",
                "address", "서울 마포구 ○○로 10, 1층",
                "directions", "홍대입구역 3번 출구에서 도보 8분\n\n 편의점 골목으로 40m 이동",
                "hours", "매일 17:00 - 다음 날 02:00\n01:00 라스트오더",
                "phone", "02-000-0000",
                "freeParking", "불가",
                "parking", "매장 내 주차 공간은 없어요.",
                "link", "https://blog.naver.com/example"));
        assertEquals("""
                온기국수 위치 및 주차정보

                📍주소
                서울 마포구 ○○로 10, 1층
                🧭찾아오시는 길
                홍대입구역 3번 출구에서 도보 8분
                편의점 골목으로 40m 이동
                ⏰영업시간
                매일 17:00 - 다음 날 02:00
                01:00 라스트오더
                📞전화번호
                02-000-0000
                🚗무료주차
                불가
                🅿️주차 안내
                매장 내 주차 공간은 없어요.
                🌐블로그
                https://blog.naver.com/example""", InfoBlock.of(memo).text());
    }

    @Test
    void 비운_항목은_빼고_모두_비우면_안내도_없다() {
        assertEquals("온기국수 위치 및 이용정보\n\n📞전화번호\n02-000-0000",
                InfoBlock.of(Memo.of(Category.CAFE, Map.of("name", "온기국수", "phone", "02-000-0000"))).text());
        assertTrue(InfoBlock.of(Memo.of(Category.CAFE, Map.of("name", "온기국수"))).isEmpty());
        assertTrue(InfoBlock.of(Memo.of(Category.CONTENT, Map.of("name", "작품", "phone", "02-000-0000"))).isEmpty());
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "제목: 국수\n\n안녕하세요!\n\n[위치 정보]\n\n■ 막국수\n쫄깃해요.",
        "제목: 국수\n\n안녕하세요!\n■ **[위치정보]**\n■ 막국수\n쫄깃해요.",
        "제목: 국수\n\n안녕하세요!\n\n📍 [위치 정보] 🚗✨\n\n■ 막국수\n쫄깃해요.",
        "제목: 국수\n\n안녕하세요!\n\n2. [위치 정보]\n\n■ 막국수\n쫄깃해요.",
        "제목: 국수\n\n안녕하세요!\n\n■ 막국수\n쫄깃해요.",
        "제목: 국수\n\n안녕하세요!\n\n[위치 정보]\n\n■ 막국수\n쫄깃해요.\n\n[위치 정보]"
    })
    void 표시가_있든_없든_도입부_다음에_한_번_넣는다(String post) {
        assertEquals("제목: 국수\n\n안녕하세요!\n\n안내\n\n■ 막국수\n쫄깃해요.", INFO.placeIn(post));
    }

    @Test
    void 도입부에_중제목이_있거나_중제목이_없는_글에도_넣는다() {
        assertEquals("제목: 국수\n\n■ 찾아간 이유\n점심\n\n안내\n\n■ 막국수\n쫄깃해요.",
                INFO.placeIn("제목: 국수\n\n■ 찾아간 이유\n점심\n\n■ 막국수\n쫄깃해요."));
        assertEquals("안녕하세요!\n\n안내\n\n쫄깃해요.", INFO.placeIn("안녕하세요!\n\n쫄깃해요."));
        assertEquals("안녕하세요!\n\n안내", INFO.placeIn("안녕하세요!"));
    }

    @Test
    void 안내가_없으면_표시만_지운다() {
        InfoBlock empty = new InfoBlock("");
        assertEquals("안녕하세요!\n\n쫄깃해요.", empty.placeIn("안녕하세요!\n\n[위치 정보]\n\n쫄깃해요."));
        assertEquals("안녕하세요!\n\n\n쫄깃해요.", empty.placeIn("안녕하세요!\n\n\n쫄깃해요."));
    }
}
