package com.blogwriter.form;

import java.util.List;

/** 제목으로 묶인 입력 칸들입니다. note는 제목 아래에 보여 줄 안내이며 없으면 비어 있습니다. */
public record FormSection(String title, String note, List<FormField> fields) {

    FormSection(String title, List<FormField> fields) {
        this(title, "", fields);
    }
}
