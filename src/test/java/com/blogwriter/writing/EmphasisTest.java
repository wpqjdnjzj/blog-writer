package com.blogwriter.writing;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.blogwriter.writing.Emphasis.Level;
import com.blogwriter.writing.Emphasis.Part;
import java.util.List;
import org.junit.jupiter.api.Test;

class EmphasisTest {

    @Test
    void 한_겹과_두_겹을_나눈다() {
        assertEquals(List.of(new Part("면이 ", Level.NONE), new Part("정말 쫄깃", Level.STRONG), new Part("하고 ", Level.NONE),
                new Part("또 갈래요!", Level.STRONGEST)), Emphasis.split("면이 {정말 쫄깃}하고 {{또 갈래요!}}"));
        assertEquals(List.of(new Part("그냥 글", Level.NONE)), Emphasis.split("그냥 글"));
    }

    @Test
    void 금액은_강조하지_않는다() {
        for (String price : new String[] {"11,000원", "1만 2천원", "29000원", "11,000"}) {
            assertEquals(List.of(new Part("막국수 " + price, Level.NONE)), Emphasis.split("막국수 {{" + price + "}}"), price);
        }
        assertEquals(List.of(new Part("가성비 최고 ", Level.STRONG), new Part("29000원이에요. ", Level.NONE), new Part("2인분", Level.STRONGEST)),
                Emphasis.split("{가성비 최고 29000}원이에요. {{2인분}}"));
    }

    @Test
    void 표시를_빼면_글자만_남는다() {
        assertEquals("막국수는 11,000원이고 $1도 그대로예요.", Emphasis.strip("막국수는 {11,000원}이고 {{$1}}도 그대로예요."));
        assertEquals("닫지 않은 {표시는 그대로 두고 {} 빈 표시도 그대로", Emphasis.strip("닫지 않은 {표시는 그대로 두고 {} 빈 표시도 그대로"));
    }

    @Test
    void 여러_줄을_묶으면_줄마다_나눈다() {
        assertEquals("{{겉은 바삭,}}\n{{속은 촉촉!}} 최고\n\n{하나}\n\n{둘}", Emphasis.perLine("{{겉은 바삭,\n속은 촉촉!}} 최고\n\n{하나\n\n둘}"));
    }
}
