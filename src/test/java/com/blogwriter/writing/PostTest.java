package com.blogwriter.writing;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class PostTest {

    @ParameterizedTest
    @ValueSource(strings = {
        "제목: 좋은 집\n\n## 소개\n**정말** 좋아요\n- 하나",
        "[제목: 좋은 집]\n\n### ■ 소개\n정말 좋아요\n* 하나",
        "**제목: 좋은 집**\r\n\r\n■ 소개\r\n정말 좋아요\r\n· 하나"
    })
    void 제목과_본문을_나누고_마크다운_기호를_지운다(String raw) {
        assertEquals(new Post("좋은 집", "■ 소개\n정말 좋아요\n· 하나"), Post.parse(raw));
    }

    @Test
    void 제목이_없으면_전부_본문이다() {
        assertEquals(new Post("", "그냥 글"), Post.parse("그냥 글"));
    }
}
