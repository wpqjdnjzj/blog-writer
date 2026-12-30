package com.blogwriter.writing;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** 본문을 확인한 뒤 글 끝에 붙이는 꿀팁, FAQ, 3줄 결론입니다. */
public final class Ending {

    public static final String TIPS = "제가 직접 가보고 알게 된 꿀팁 💡";
    public static final String FAQ = "자주 물어볼 것 같은 질문 (FAQ) 🔎";
    public static final String SUMMARY = "3줄 결론";

    /** 마무리의 첫 제목입니다. AI가 "■"를 빼거나 "##", "**"를 붙여도 찾습니다. */
    private static final Pattern START = Pattern.compile(
            "(?m)^[^\\n가-힣A-Za-z0-9]*(?:제가 직접 가 ?보고 알게 된 꿀팁|자주 물어볼 것 같은 질문|3줄 결론)");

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

    /** 글 끝에 마무리를 붙입니다. 이미 붙어 있으면 새 마무리로 바꿉니다. AI가 앞에 덧붙인 인사말은 뺍니다. */
    public static String attach(String post, String answer) {
        Matcher start = START.matcher(answer);
        String ending = start.find() ? answer.substring(start.start()) : answer;
        return (bodyOf(post) + "\n\n" + ending.strip()).strip();
    }
}
