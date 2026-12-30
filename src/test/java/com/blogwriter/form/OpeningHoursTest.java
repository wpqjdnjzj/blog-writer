package com.blogwriter.form;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class OpeningHoursTest {

    /** 다시 저장해도 결과가 달라지지 않는지 함께 봅니다. */
    private static void assertTidy(String expected, String copied) {
        assertEquals(expected, OpeningHours.tidy(copied));
        assertEquals(expected, OpeningHours.tidy(expected));
    }

    @Test
    void 요일마다_같으면_매일로_줄이고_복사한_순간의_상태는_뺀다() {
        StringBuilder copied = new StringBuilder("영업시간\n영업 중다음 날 02:00에 영업 종료다음 날 2시 0분에 영업 종료");
        "수목금토일월화".chars().forEach(day -> copied.append('\n').append((char) day).append("\n16:00 - 다음 날 02:00\n01:00 라스트오더"));
        assertTidy("매일 16:00 - 다음 날 02:00\n01:00 라스트오더", copied + "\n접기");
        assertTidy("매일 11:00 - 22:00", "영업 전11:00에 영업 시작11시 0분에 영업 시작\n매일\n11:00 - 22:00");
    }

    @Test
    void 시간이_다른_요일은_나눠_적는다() {
        assertTidy("""
                월 정기휴무 (매주 월요일)
                화~금 11:00 - 21:00
                15:00 - 17:00 브레이크타임
                토, 일 12:00 - 20:00""", """
                오늘 휴무
                금
                11:00 - 21:00
                15:00 - 17:00 브레이크타임
                토
                12:00 - 20:00
                일
                12:00 - 20:00
                월
                정기휴무 (매주 월요일)
                화
                11:00 - 21:00
                15:00 - 17:00 브레이크타임
                수
                11:00 - 21:00
                15:00 - 17:00 브레이크타임
                목
                11:00 - 21:00
                15:00 - 17:00 브레이크타임""");
        assertTidy("월, 수 10:00 - 18:00\n목 휴무", "목휴무\n수10:00 - 18:00\n월10:00 - 18:00");
    }

    @Test
    void 날짜가_붙은_요일과_없는_요일을_지어내지_않는다() {
        assertTidy("월~수 10:00 - 20:00\n목(1/1) 신정 휴무",
                "월\n10:00 - 20:00\n화\n10:00 - 20:00\n수\n10:00 - 20:00\n목(1/1)\n신정 휴무");
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "", "매일 17:00 - 다음 날 02:00\n01:00 라스트오더", "11:00~20:30\n월요일 휴무", "11:00~20:30, 월요일 휴무",
        "평일 11:00~21:00\n토요일 12:00~20:00\n일요일 휴무", "영업 종료 22:00", "입실 15:00, 퇴실 11:00",
        "영업 중다음 날 02:00에 영업 종료"
    })
    void 직접_적은_내용은_그대로_둔다(String typed) {
        assertEquals(typed, OpeningHours.tidy(typed));
    }
}
