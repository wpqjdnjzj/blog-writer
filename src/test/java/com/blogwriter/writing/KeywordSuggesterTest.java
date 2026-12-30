package com.blogwriter.writing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.blogwriter.form.Category;
import com.blogwriter.form.Memo;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class KeywordSuggesterTest {

    private List<String> suggest(Category category, Map<String, String> values) {
        return new KeywordSuggester().suggest(Memo.of(category, values)).stream().map(Keyword::word).toList();
    }

    @Test
    void 지역과_업종과_메뉴를_조합한다() {
        assertEquals(
                List.of("강남역 맛집", "강남역 맛집 추천", "강남역 막국수", "강남역 막국수 맛집", "강남역 온기국수",
                        "온기국수", "온기국수 후기"),
                suggest(Category.RESTAURANT, Map.of("name", "온기국수", "area", "강남역", "main", "막국수")));
    }

    @Test
    void 메모에_근거가_있을_때만_추천한다() {
        List<String> words = suggest(Category.CAFE, Map.of(
                "name", "느린오후", "area", "연남동, 홍대", "tip", "20분 기다렸어요", "freeParking", "불가"));
        assertTrue(words.containsAll(List.of("연남동 카페", "홍대 카페", "느린오후 웨이팅", "느린오후 주차")), words.toString());
        assertTrue(!words.contains("느린오후 가격") && !words.contains("느린오후 예약"), words.toString());
    }

    @Test
    void 가격의_쉼표를_메뉴_구분으로_착각하지_않는다() {
        List<String> words = suggest(Category.CAFE, Map.of("name", "느린오후", "area", "연남동", "main", "밤 라떼 6,500원, 소금빵"));
        assertTrue(words.containsAll(List.of("연남동 밤 라떼", "연남동 소금빵")), words.toString());
        assertTrue(words.stream().noneMatch(word -> word.matches(".*\\d.*")), words.toString());
    }

    @Test
    void 이름이_없으면_추천하지_않는다() {
        assertEquals(List.of(), suggest(Category.CAFE, Map.of("area", "연남동")));
    }
}
