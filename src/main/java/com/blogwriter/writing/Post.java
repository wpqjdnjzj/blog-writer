package com.blogwriter.writing;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** AI가 써 준 글을 블로그 편집기에 붙여넣기 좋게 제목과 본문으로 나눈 것입니다. 본문의 강조 표시는 남겨 둡니다. */
public record Post(String title, String body) {

    private static final Pattern TITLE = Pattern.compile("^(?:■\\s*)?\\[?\\s*제목\\s*[::]\\s*([^\\n]+)\\n?");

    public static Post parse(String raw) {
        String text = raw.replace("\r\n", "\n")
                .replaceAll("(?m)^```.*$", "")
                .replaceAll("(?m)^[ \\t]*#{1,6}[ \\t]+(?:■[ \\t]*)?", "■ ")
                .replaceAll("\\*\\*(.+?)\\*\\*", "$1")
                .replaceAll("(?m)^[ \\t]*[*-][ \\t]+", "· ")
                .replaceAll("\\n{3,}", "\n\n")
                .strip();
        Matcher matcher = TITLE.matcher(text);
        if (!matcher.find()) {
            return new Post("", text);
        }
        String title = matcher.group(1).replaceAll("]\\s*$", "").strip();
        return new Post(Emphasis.strip(title), text.substring(matcher.end()).strip());
    }
}
