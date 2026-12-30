package com.blogwriter.web;

import com.blogwriter.form.Category;
import java.util.List;
import java.util.Map;

/** 가상의 가게로 만든 체험용 예시입니다. 글에는 사실 확인이 찾아야 할 오류를 일부러 넣었습니다. */
final class SampleDraft {

    private static final String POST = """
            제목: 연남동 온기국수, 들기름 향이 진한 막국수 맛집

            안녕하세요, 하루예요!
            오늘은 들기름 막국수를 먹으러
            연남동 온기국수에 다녀왔어요 ㅎㅎ
            근처에 볼일이 있던 토요일이라
            동료와 함께 점심을 먹고 왔습니다!

            [위치 정보]

            ■ 연남동 온기국수 방문 후기
            토요일 낮 12시에 갔는데요
            20분 기다렸다가 들어갔어요.
            창가 자리가 넓고 조용하더라고요!
            주차는 건물 뒤에 할 수 있어요.

            ■ 온기국수 주문 List
            들기름 막국수 12,000원
            메밀전 8,000원

            ■ 들기름 막국수 후기
            들기름 향이 진하고
            면이 쫄깃했어요 ⭐

            ■ 메밀전 후기
            가장자리가 바삭하더라고요 ㅎㅎ
            메밀은 국내산만 쓴다고 해요.

            ■ 총평
            여름에 또 가고 싶어요!""";

    private SampleDraft() {
    }

    static Draft create() {
        Draft draft = new Draft();
        draft.setCategory(Category.RESTAURANT);
        draft.setNickname("하루");
        draft.setValues(Map.ofEntries(
                Map.entry("name", "온기국수"),
                Map.entry("area", "연남동"),
                Map.entry("reason", "근처에 볼일이 있어 점심을 먹으러 갔어요"),
                Map.entry("main", "들기름 막국수"),
                Map.entry("price", "11,000원"),
                Map.entry("review", "들기름 향이 진하고 면이 쫄깃했어요"),
                Map.entry("side", "메밀전 8,000원"),
                Map.entry("sideReview", "가장자리가 바삭했어요"),
                Map.entry("space", "창가 자리가 넓고 조용해요"),
                Map.entry("tip", "토요일 12시에 20분 기다렸어요"),
                Map.entry("revisit", "여름에 또 가고 싶어요"),
                Map.entry("address", "서울 마포구 ○○로 10, 1층"),
                Map.entry("directions", "홍대입구역 3번 출구에서 걸어서 8분"),
                Map.entry("hours", "11:00~20:30\n월요일 휴무"),
                Map.entry("phone", "02-000-0000")));
        draft.setKeywords(List.of("연남동 온기국수", "연남동 들기름 막국수 맛집"));
        draft.setPost(POST);
        return draft;
    }
}
