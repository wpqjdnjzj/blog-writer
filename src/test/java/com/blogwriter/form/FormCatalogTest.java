package com.blogwriter.form;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class FormCatalogTest {

    @ParameterizedTest
    @EnumSource(Category.class)
    void 카테고리_안에서_칸_이름이_겹치지_않는다(Category category) {
        List<String> labels = FormCatalog.fieldsOf(category).stream().map(FormField::label).toList();
        assertEquals(labels.size(), labels.stream().distinct().count(), labels.toString());
    }

    @ParameterizedTest
    @EnumSource(value = Category.class, names = {"PLACE", "LODGING", "BEAUTY", "CONTENT"})
    void 음식과_관계없는_카테고리에는_음식_칸이_없다(Category category) {
        String form = FormCatalog.sectionsOf(category).toString();
        assertFalse(form.matches("(?s).*(메뉴|먹어 본|가게).*"), form);
    }

    @Test
    void 메모에는_보이는_칸_중_적은_것만_담는다() {
        Memo memo = Memo.of(Category.CONTENT, Map.of("name", " 작품 ", "area", " ", "phone", "02-000-0000"));
        assertEquals(Map.of("name", "작품"), memo.values());
        assertEquals(List.of("area"), memo.missingRequired().stream().map(FormField::id).toList());
    }

    @Test
    void 없는_이름을_받으면_카테고리는_null_분위기는_기본값이다() {
        assertEquals(null, Category.from("없음"));
        assertEquals(null, Category.from(null));
        assertEquals(Mood.FRIENDLY, Mood.from(null));
        assertTrue(Mood.from("calm") == Mood.CALM);
    }
}
