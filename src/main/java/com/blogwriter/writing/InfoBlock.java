package com.blogwriter.writing;

import com.blogwriter.form.Memo;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/** 도입부 다음에 넣는 위치·주차 안내입니다. AI가 옮겨 적다 틀리지 않도록 메모에 적은 그대로 프로그램이 넣습니다. */
public record InfoBlock(String text) {

    /** AI가 안내를 넣을 자리에 남기는 표시입니다. "📍 ■ **[위치 정보]** 📍"처럼 꾸며도 줄 전체를 표시로 봅니다. */
    public static final String MARK = "[위치 정보]";

    private static final Pattern MARK_PATTERN = Pattern.compile(
            "(?m)(?:^(?:\\d{1,2}[.)])?[^\\n\\p{L}\\p{N}\\[]*)?\\[\\s*위치\\s*정보\\s*][^\\n\\p{L}\\p{N}]*");
    private static final Pattern TITLE = Pattern.compile("^(?:■|#{1,6})?\\s*\\[?\\s*제목\\s*[::][^\\n]*");
    private static final Pattern HEADING = Pattern.compile("(?m)^[ \\t]*(?:■|#{1,6}[ \\t])");
    private static final Pattern INFO_TITLE = Pattern.compile("(?:.+ )?위치 및 (?:주차|이용)정보");
    private static final int MAX_LABEL = 12;
    private static final Map<String, String> ICONS = Map.of(
            "address", "📍",
            "directions", "🧭",
            "hours", "⏰",
            "phone", "📞",
            "freeParking", "🚗",
            "parking", "🅿️",
            "link", "🌐");

    /** 적은 항목만 화면의 칸 순서대로 담습니다. 하나도 적지 않았으면 비어 있습니다. */
    public static InfoBlock of(Memo memo) {
        String items = memo.filledFields().stream()
                .filter(field -> contains(field.id()))
                .map(field -> ICONS.get(field.id()) + field.label() + "\n"
                        + memo.get(field.id()).replaceAll("\\s*\\n\\s*", "\n"))
                .collect(Collectors.joining("\n"));
        if (items.isEmpty()) {
            return new InfoBlock("");
        }
        String kind = memo.has("freeParking") || memo.has("parking") ? "주차정보" : "이용정보";
        return new InfoBlock((memo.get("name") + " 위치 및 " + kind).strip() + "\n\n" + items);
    }

    /** 이 안내에 들어가는 칸인지 알려 줍니다. */
    static boolean contains(String fieldId) {
        return ICONS.containsKey(fieldId);
    }

    /** 글에 넣어 둔 안내의 첫 줄인지 알려 줍니다. */
    static boolean isTitle(String line) {
        return INFO_TITLE.matcher(line).matches();
    }

    /** "⏰영업시간"처럼 안내 항목의 이름을 적은 줄인지 알려 줍니다. */
    static boolean isLabel(String line) {
        return line.length() <= MAX_LABEL && ICONS.values().stream().anyMatch(line::startsWith);
    }

    public static boolean isMarked(String post) {
        return MARK_PATTERN.matcher(post).find();
    }

    public boolean isEmpty() {
        return text.isEmpty();
    }

    /** 표시가 있는 자리에 안내를 넣습니다. AI가 표시를 빠뜨렸으면 도입부 다음에 넣습니다. */
    public String placeIn(String post) {
        Matcher mark = MARK_PATTERN.matcher(post);
        boolean marked = mark.find();
        if (!marked && isEmpty()) {
            return post;
        }
        int start = marked ? mark.start() : introEnd(post);
        int end = marked ? mark.end() : start;
        String rest = MARK_PATTERN.matcher(post.substring(end)).replaceAll("");
        return Stream.of(post.substring(0, start), text, rest)
                .map(String::strip)
                .filter(part -> !part.isEmpty())
                .collect(Collectors.joining("\n\n"));
    }

    /** 제목 다음에 글이 나온 뒤 처음 만나는 중제목의 위치입니다. 중제목이 없으면 첫 문단의 끝입니다. */
    private static int introEnd(String post) {
        Matcher title = TITLE.matcher(post);
        int intro = title.find() ? title.end() : 0;
        while (intro < post.length() && Character.isWhitespace(post.charAt(intro))) {
            intro++;
        }
        Matcher heading = HEADING.matcher(post);
        while (heading.find()) {
            if (heading.start() > intro) {
                return heading.start();
            }
        }
        int paragraphEnd = post.indexOf("\n\n", intro);
        return paragraphEnd < 0 ? post.length() : paragraphEnd;
    }
}
