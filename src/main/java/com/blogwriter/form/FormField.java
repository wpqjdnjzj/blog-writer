package com.blogwriter.form;

/** 메모 입력 칸 하나입니다. size는 화면에서 차지하는 크기(half, full, long)입니다. */
public record FormField(String id, String label, String placeholder, String size, boolean required) {

    FormField withText(String newLabel, String newPlaceholder) {
        return new FormField(id, newLabel, newPlaceholder, size, required);
    }
}
