package com.blogwriter.form;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** 사용자가 적은 메모입니다. 지금 카테고리에 있는 칸 중 실제로 적은 것만 화면 순서대로 담습니다. */
public record Memo(Category category, Map<String, String> values) {

    public static Memo of(Category category, Map<String, String> raw) {
        Map<String, String> filled = new LinkedHashMap<>();
        for (FormField field : FormCatalog.fieldsOf(category)) {
            String value = raw.getOrDefault(field.id(), "").strip();
            if (!value.isEmpty()) {
                filled.put(field.id(), value);
            }
        }
        return new Memo(category, filled);
    }

    public String get(String id) {
        return values.getOrDefault(id, "");
    }

    public boolean has(String id) {
        return values.containsKey(id);
    }

    public List<FormField> filledFields() {
        return FormCatalog.fieldsOf(category).stream().filter(field -> has(field.id())).toList();
    }

    public List<FormField> emptyFields() {
        return FormCatalog.fieldsOf(category).stream().filter(field -> !has(field.id())).toList();
    }

    public List<FormField> missingRequired() {
        return emptyFields().stream().filter(FormField::required).toList();
    }

    /** 칸 이름 없이 적은 내용만 이어 붙입니다. */
    public String text() {
        return String.join("\n", values.values());
    }

    /** 지시문에 넣을 "- 칸 이름: 내용" 목록입니다. */
    public String toLines() {
        return filledFields().stream()
                .map(field -> "- " + field.label() + ": " + get(field.id()))
                .collect(Collectors.joining("\n"));
    }
}
