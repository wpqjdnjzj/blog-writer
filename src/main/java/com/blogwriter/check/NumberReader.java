package com.blogwriter.check;

import java.util.ArrayList;
import java.util.BitSet;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import java.util.regex.MatchResult;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** 글에서 전화번호, 시각, 금액, 단위가 붙은 수를 찾아 비교하기 쉬운 값으로 바꿉니다. */
public class NumberReader {

    private record Rule(Pattern pattern, Function<MatchResult, Set<String>> keys) {
    }

    private static final String NUMBER = "\\d[\\d,]*(?:\\.\\d+)?";
    private static final String DAYTIME = "(?:(오전|오후|아침|점심|낮|저녁|밤|새벽)\\s*)?";
    /** "원두", "원하는"처럼 금액이 아닌 말을 제외합니다. */
    private static final String WON = "원(?![두하래산룸형조플])";
    private static final String UNITS = "시간|분|층|호선|번|명|인분|인|개월|개|종류|가지|월|일|년|주|km|m|미터|평|석|테이블|잔|조각"
            + "|박|부작|화|회|%|퍼센트|세|살|대|배|kg|g|그램|ml|L|호|도";

    /** "1. ", "Q1. ", "3줄 결론"처럼 순서나 제목에 쓴 숫자는 사실이 아니므로 읽지 않습니다. */
    private static final Pattern NUMBERING = Pattern.compile(
            "(?m)^[ \\t]*[QA]?\\d{1,2}[.)](?!\\d)|\\d\\uFE0F?\\u20E3|\\d줄(?= ?(?:결론|요약))");

    /** 위에 있는 규칙이 먼저 읽은 자리는 아래 규칙이 다시 읽지 않습니다. */
    private static final List<Rule> RULES = List.of(
            new Rule(Pattern.compile("0\\d{1,3}[-.\\s]\\d{3,4}[-.\\s]\\d{4}"),
                    m -> Set.of("phone:" + m.group().replaceAll("\\D", ""))),
            new Rule(Pattern.compile(DAYTIME + "(\\d{1,2}):(\\d{2})(?!\\d)"),
                    m -> timeKeys(m.group(1), m.group(2), m.group(3))),
            new Rule(Pattern.compile(DAYTIME + "(\\d{1,2})\\s*시(?!간)(?:\\s*(\\d{1,2})\\s*분|\\s*(반)(?![찬죽려응대]))?"),
                    m -> timeKeys(m.group(1), m.group(2), m.group(4) != null ? "30" : m.group(3))),
            new Rule(Pattern.compile("(?:(" + NUMBER + ")\\s*만\\s*)?(?:(" + NUMBER + ")\\s*천\\s*)?(" + NUMBER + ")?\\s*" + WON),
                    NumberReader::moneyKeys),
            new Rule(Pattern.compile("(?<![가-힣\\d])만\\s?" + WON), m -> Set.of("money:10000")),
            new Rule(Pattern.compile("(" + NUMBER + ")\\s*(" + UNITS + ")"),
                    m -> Set.of("count:" + plain(toNumber(m.group(1))) + m.group(2))),
            new Rule(Pattern.compile(NUMBER), m -> Set.of("number:" + plain(toNumber(m.group())))));

    public List<Mention> read(String text) {
        BitSet used = new BitSet(text.length());
        NUMBERING.matcher(text).results().forEach(numbering -> used.set(numbering.start(), numbering.end()));
        List<Mention> mentions = new ArrayList<>();
        for (Rule rule : RULES) {
            Matcher matcher = rule.pattern().matcher(text);
            while (matcher.find()) {
                int start = matcher.start();
                int end = matcher.end();
                Set<String> keys = rule.keys().apply(matcher.toMatchResult());
                int nextUsed = used.nextSetBit(start);
                if (keys.isEmpty() || (nextUsed >= 0 && nextUsed < end)) {
                    continue;
                }
                used.set(start, end);
                mentions.add(new Mention(start, end, text.substring(start, end), keys));
            }
        }
        mentions.sort(Comparator.comparingInt(Mention::start));
        return mentions;
    }

    /** 오전·오후를 적지 않은 "7시"는 7시와 19시 둘 다로 봅니다. */
    private static Set<String> timeKeys(String daytime, String hourText, String minuteText) {
        int hour = Integer.parseInt(hourText);
        int minute = minuteText == null ? 0 : Integer.parseInt(minuteText);
        if (hour > 24 || minute > 59) {
            return Set.of();
        }
        hour %= 24;
        if (daytime == null) {
            return hour < 12
                    ? Set.of(timeKey(hour, minute), timeKey(hour + 12, minute))
                    : Set.of(timeKey(hour, minute));
        }
        return Set.of(timeKey(switch (daytime) {
            case "오전", "아침", "새벽" -> hour % 12;
            case "밤" -> hour == 12 ? 0 : hour >= 6 && hour < 12 ? hour + 12 : hour;
            default -> hour < 12 ? hour + 12 : hour;
        }, minute));
    }

    private static String timeKey(int hour, int minute) {
        return "time:" + (hour * 60 + minute);
    }

    private static Set<String> moneyKeys(MatchResult match) {
        if (match.group(1) == null && match.group(2) == null && match.group(3) == null) {
            return Set.of();
        }
        double won = toNumber(match.group(1)) * 10_000 + toNumber(match.group(2)) * 1_000 + toNumber(match.group(3));
        return Set.of("money:" + plain(won));
    }

    private static double toNumber(String text) {
        return text == null ? 0 : Double.parseDouble(text.replace(",", ""));
    }

    /** 3500.0은 "3500", 3.5는 "3.5"로 씁니다. */
    private static String plain(double value) {
        return value == Math.rint(value) ? String.format("%.0f", value) : String.valueOf(value);
    }
}
