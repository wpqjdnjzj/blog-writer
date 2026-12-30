package com.blogwriter.form;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** 네이버에서 복사한 요일별 영업시간을 "매일 16:00 - 다음 날 02:00"처럼 줄입니다. */
public final class OpeningHours {

    private static final String WEEK = "월화수목금토일";
    /** "수", "수요일", "목(1/1)", "수16:00 - 22:00"처럼 요일로 시작하는 줄입니다. */
    private static final Pattern DAY = Pattern.compile(
            "(매일|[월화수목금토일])(?:요일)?(?:\\s*(\\([^)]*\\)))?(\\s*)((?:\\d|정기|휴무).*)?");
    private static final String STATUS_TIME = "(?:(?:다음 날 |내일 )?\\d{1,2}(?::\\d{2}|시(?: ?\\d{1,2}분)?)에 "
            + "(?:영업 ?(?:종료|시작)|라스트오더|브레이크 ?타임)(?: 예정)?\\s*)";
    /** 제목과 버튼, "영업 중02:00에 영업 종료"처럼 복사한 순간의 상태입니다. */
    private static final Pattern NOISE = Pattern.compile(
            "영업시간|운영시간|접기|펼쳐보기|더보기|(?:곧 )?영업 ?(?:중|전|종료|시작)\\s*" + STATUS_TIME + "*"
                    + "|오늘 휴무\\s*" + STATUS_TIME + "*|브레이크 ?타임\\s*" + STATUS_TIME + "+|" + STATUS_TIME + "+");

    private OpeningHours() {
    }

    /** 요일이 한 줄씩 나뉜 복사 형식만 정리합니다. 직접 적은 내용과 알아보지 못한 줄은 그대로 둡니다. */
    public static String tidy(String text) {
        List<String> notes = new ArrayList<>();
        Map<String, List<String>> timesByDay = new LinkedHashMap<>();
        List<String> current = notes;
        boolean copied = false;
        for (String line : text.strip().split("\\s*\\n\\s*")) {
            if (NOISE.matcher(line).matches()) {
                continue;
            }
            Matcher day = DAY.matcher(line);
            if (day.matches()) {
                copied |= day.group(4) == null || day.group(3).isEmpty();
                String date = day.group(2) == null ? "" : day.group(2);
                current = timesByDay.computeIfAbsent(day.group(1) + date, key -> new ArrayList<>());
                line = day.group(4);
            }
            if (line != null && !current.contains(line)) {
                current.add(line);
            }
        }
        if (!copied || (timesByDay.size() < 2 && !timesByDay.containsKey("매일"))) {
            return text;
        }
        List<String> result = new ArrayList<>(notes);
        groupByTimes(timesByDay).forEach((times, days) ->
                result.add((label(days) + " " + String.join("\n", times)).strip()));
        return String.join("\n", result);
    }

    /** 시간이 같은 요일을 월요일부터 순서대로 묶습니다. */
    private static Map<List<String>, List<String>> groupByTimes(Map<String, List<String>> timesByDay) {
        Map<List<String>, List<String>> groups = new LinkedHashMap<>();
        timesByDay.keySet().stream()
                .sorted(Comparator.comparingInt(OpeningHours::indexOf))
                .forEach(day -> groups.computeIfAbsent(timesByDay.get(day), key -> new ArrayList<>()).add(day));
        return groups;
    }

    /** 일곱 요일이 모두 있으면 "매일", 사흘 넘게 이어지면 "월~금"으로 줄입니다. 날짜가 붙은 요일은 따로 적습니다. */
    private static String label(List<String> days) {
        if (days.stream().mapToInt(OpeningHours::indexOf).filter(index -> index >= 0).distinct().count() == WEEK.length()) {
            return "매일";
        }
        List<String> labels = new ArrayList<>();
        int from = 0;
        while (from < days.size()) {
            int to = from;
            while (to + 1 < days.size() && days.get(to).length() == 1 && days.get(to + 1).length() == 1
                    && indexOf(days.get(to + 1)) == indexOf(days.get(to)) + 1) {
                to++;
            }
            if (to - from >= 2) {
                labels.add(days.get(from) + "~" + days.get(to));
            } else {
                labels.addAll(days.subList(from, to + 1));
            }
            from = to + 1;
        }
        return String.join(", ", labels);
    }

    /** 월요일이 0이고, "매일"은 -1이라 맨 앞에 옵니다. */
    private static int indexOf(String day) {
        return WEEK.indexOf(day.charAt(0));
    }
}
