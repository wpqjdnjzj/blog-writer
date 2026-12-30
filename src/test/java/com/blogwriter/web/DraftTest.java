package com.blogwriter.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.blogwriter.form.Category;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class DraftTest {

    private static final String AI_POST = "안녕하세요!\n\n[위치 정보]\n\n■ 막국수\n쫄깃해요.";

    private final Draft draft = new Draft();

    @BeforeEach
    void writeMemo() {
        draft.setCategory(Category.RESTAURANT);
        draft.setValues(Map.of("name", "온기국수", "area", "연남동", "phone", "02-000-0000"));
    }

    @Test
    void 받은_글에_안내를_넣고_다시_저장해도_한_번만_넣는다() {
        draft.setPost(AI_POST);
        assertTrue(draft.getPost().contains("안녕하세요!\n\n온기국수 위치 및 이용정보\n\n📞전화번호\n02-000-0000\n\n■ 막국수"));
        String saved = draft.getPost();
        draft.setPost(saved);
        assertEquals(saved, draft.getPost());
    }

    @Test
    void 안내까지_넣은_완성본을_다시_붙여넣으면_또_넣지_않는다() {
        draft.setPost(AI_POST);
        String finished = draft.getPost();
        draft.setPost("");
        draft.setPost(finished);
        assertEquals(finished, draft.getPost());
        draft.getValues().put("phone", "02-111-1111");
        draft.updateInfo();
        assertEquals(finished.replace("02-000-0000", "02-111-1111"), draft.getPost());
    }

    @Test
    void 메모를_고치면_글에_넣은_안내도_바뀐다() {
        draft.setPost(AI_POST);
        draft.getValues().put("phone", "02-111-1111");
        draft.updateInfo();
        assertTrue(draft.getPost().contains("02-111-1111") && !draft.getPost().contains("02-000-0000"));
        draft.getValues().put("phone", "");
        draft.updateInfo();
        assertEquals("안녕하세요!\n\n■ 막국수\n쫄깃해요.", draft.getPost());
    }

    @Test
    void 글에서_직접_지운_안내는_다시_넣지_않는다() {
        draft.setPost(AI_POST);
        draft.setPost("안녕하세요!\n\n■ 막국수\n쫄깃해요.");
        assertFalse(draft.getPost().contains("위치 및"));
        draft.setPost(AI_POST);
        assertTrue(draft.getPost().contains("위치 및"));
    }

    @Test
    void 글을_비우고_새_글을_받으면_다시_넣는다() {
        draft.setPost(AI_POST);
        draft.setPost("");
        assertEquals("", draft.getPost());
        draft.setPost("안녕하세요!\n\n■ 막국수\n쫄깃해요.");
        assertTrue(draft.getPost().contains("위치 및"));
    }
}
