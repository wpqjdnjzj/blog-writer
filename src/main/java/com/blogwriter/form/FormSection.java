package com.blogwriter.form;

import java.util.List;

/** 제목으로 묶인 입력 칸들입니다. */
public record FormSection(String title, List<FormField> fields) {
}
