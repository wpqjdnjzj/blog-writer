package com.blogwriter.writing;

import com.blogwriter.check.Mention;
import com.blogwriter.check.NumberReader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * 글에서 강조할 말을 묶는 표시입니다. {한 겹}은 굵은 밑줄, {{두 겹}}은 빨간색 굵은 밑줄이 됩니다.
 * "**"는 AI 채팅 화면이 서식으로 바꿔 버려 복사할 때 사라질 수 있으므로 쓰지 않습니다.
 */
public final class Emphasis {

    public enum Level { NONE, STRONG, STRONGEST }

    public record Part(String text, Level level) {
    }

    private static final Pattern MARKED = Pattern.compile("\\{\\{([^{}]+)}}|\\{([^{}]+)}");

    private Emphasis() {
    }

    /** 표시를 뺀 글입니다. 사실 확인과 글자 수 세기처럼 내용만 볼 때 씁니다. */
    public static String strip(String text) {
        return MARKED.matcher(text).replaceAll(mark -> Matcher.quoteReplacement(word(mark.group(1), mark.group(2))));
    }

    /** 한 줄을 강조한 말과 나머지로 나눕니다. 금액은 묶여 있어도 강조하지 않습니다. */
    static List<Part> split(String line) {
        String plain = strip(line);
        Level[] levels = new Level[plain.length()];
        Arrays.fill(levels, Level.NONE);
        Matcher mark = MARKED.matcher(line);
        int removed = 0;
        while (mark.find()) {
            boolean strongest = mark.group(1) != null;
            int start = mark.start() - removed;
            int end = start + word(mark.group(1), mark.group(2)).length();
            Arrays.fill(levels, start, end, strongest ? Level.STRONGEST : Level.STRONG);
            removed += strongest ? 4 : 2;
        }
        new NumberReader().read(plain).stream().filter(Emphasis::isPrice)
                .forEach(price -> Arrays.fill(levels, price.start(), price.end(), Level.NONE));

        List<Part> parts = new ArrayList<>();
        int start = 0;
        for (int i = 1; i <= plain.length(); i++) {
            if (i == plain.length() || levels[i] != levels[start]) {
                parts.add(new Part(plain.substring(start, i), levels[start]));
                start = i;
            }
        }
        return parts;
    }

    /** "11,000원"뿐 아니라 메뉴판처럼 단위 없이 쓴 "11,000"도 금액으로 봅니다. */
    private static boolean isPrice(Mention mention) {
        return mention.keys().stream().anyMatch(key -> key.startsWith("money:")) || mention.text().contains(",");
    }

    /** 여러 줄을 한꺼번에 묶은 표시를 줄마다 하나씩으로 나눕니다. */
    static String perLine(String text) {
        return MARKED.matcher(text).replaceAll(mark -> {
            String open = mark.group(1) == null ? "{" : "{{";
            String close = mark.group(1) == null ? "}" : "}}";
            return Matcher.quoteReplacement(word(mark.group(1), mark.group(2)).lines()
                    .map(line -> line.isBlank() ? "" : open + line.strip() + close)
                    .collect(Collectors.joining("\n")));
        });
    }

    private static String word(String strongest, String strong) {
        return strongest == null ? strong : strongest;
    }
}
