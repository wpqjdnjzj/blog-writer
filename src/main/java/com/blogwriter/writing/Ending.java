package com.blogwriter.writing;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/** 본문을 확인한 뒤 글 끝에 붙이는 꿀팁, FAQ, 3줄 결론입니다. */
public final class Ending {

    public static final String TIPS = "제가 직접 가보고 알게 된 꿀팁 💡";
    public static final String FAQ = "자주 물어볼 것 같은 질문 (FAQ) 🔎";
    public static final String SUMMARY = "3줄 결론";

    /** 마무리의 첫 제목입니다. AI가 "■"를 빼거나 "##", "**"를 붙여도 찾습니다. */
    private static final Pattern START = Pattern.compile(
            "(?m)^[^\\n가-힣A-Za-z0-9]*(?:제가 직접 가 ?보고 알게 된 꿀팁|자주 물어볼 것 같은 질문|3줄 결론)");

    /** 이모지와 그 앞의 공백입니다. ©, ®, ™는 이름에 쓰이므로 남깁니다. */
    private static final Pattern EMOJI = Pattern.compile(
            "[ \\t]*(?:[\\p{IsExtended_Pictographic}\\p{IsEmoji_Modifier}\\x{1F1E6}-\\x{1F1FF}&&[^©®™]][\\x{FE0F}\\x{200D}]*)+");

    private Ending() {
    }

    public static boolean isIn(String post) {
        return START.matcher(post).find();
    }

    /** 꿀팁, FAQ, 3줄 결론의 제목 줄인지 알려 줍니다. */
    static boolean isHeading(String line) {
        return START.matcher(line).lookingAt();
    }

    /** 마무리를 뺀 본문입니다. */
    public static String bodyOf(String post) {
        Matcher start = START.matcher(post);
        return start.find() ? post.substring(0, start.start()).strip() : post;
    }

    /** 글 끝에 마무리를 붙입니다. 이미 붙어 있으면 새 마무리로 바꿉니다. AI가 덧붙인 인사말과 이모지는 뺍니다. */
    public static String attach(String post, String answer) {
        Matcher start = START.matcher(answer);
        String ending = start.find() ? answer.substring(start.start()) : answer;
        String plain = EMOJI.matcher(ending).replaceAll("").lines()
                .map(line -> withTitle(line.strip()))
                .collect(Collectors.joining("\n"))
                .replaceAll("\\n{3,}", "\n\n");
        return (bodyOf(post) + "\n\n" + plain.strip()).strip();
    }

    /** 제목 줄이면 "■"와 정해 둔 이모지가 있는 모양으로 맞춥니다. */
    private static String withTitle(String line) {
        return Stream.of(TIPS, FAQ, SUMMARY)
                .filter(title -> letters(title).equals(letters(line)))
                .findFirst().map(title -> "■ " + title).orElse(line);
    }

    private static String letters(String text) {
        return text.replaceAll("[^\\p{L}\\p{N}]", "");
    }
}
