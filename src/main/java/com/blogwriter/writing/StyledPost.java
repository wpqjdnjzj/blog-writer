package com.blogwriter.writing;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/** 본문을 서식과 함께 블로그 편집기에 붙여넣을 수 있도록 줄마다 모양을 정한 것입니다. */
public record StyledPost(List<Line> lines) {

    public enum Kind { HEADING, BOLD, TEXT, BLANK }

    /** text에는 강조 표시가 남아 있습니다. color는 꿀팁, FAQ, 3줄 결론의 제목에 칠하는 배경색이고 다른 줄에서는 비어 있습니다. */
    public record Line(Kind kind, String text, String color) {

        private static final Line BLANK = new Line(Kind.BLANK, "", "");

        public List<Emphasis.Part> getParts() {
            return Emphasis.split(text);
        }
    }

    private enum Section { BODY, INFO, TIPS, FAQ, SUMMARY }

    private static final String PINK = "#ffc8c8";
    private static final String YELLOW = "#fff593";
    private static final String SKY = "#9bdfff";

    private static final Pattern QUESTION = Pattern.compile("^Q\\s*\\d*\\s*[.:)].*");
    private static final Pattern ANSWER = Pattern.compile("^A\\s*\\d*\\s*[.:)].*");
    private static final Pattern NUMBERED = Pattern.compile("^\\d{1,2}[.)].*");

    /** Post로 제목을 떼어 낸 본문을 받습니다. */
    public static StyledPost of(String body) {
        List<Line> lines = new ArrayList<>();
        Section section = Section.BODY;
        boolean question = false;
        boolean afterBlank = false;
        for (String row : Emphasis.perLine(body).lines().map(String::strip).toList()) {
            String plain = Emphasis.strip(row);
            if (row.isEmpty()) {
                question = false;
                afterBlank = true;
                continue;
            }
            Line last = lines.isEmpty() ? null : lines.getLast();
            if (isHeading(plain)) {
                section = sectionOf(plain);
                if (last != null) {
                    lines.add(Line.BLANK);
                    lines.add(Line.BLANK);
                }
                lines.add(new Line(Kind.HEADING, plain.replaceFirst("^■\\s*", ""), switch (section) {
                    case TIPS -> PINK;
                    case FAQ -> YELLOW;
                    case SUMMARY -> SKY;
                    case BODY, INFO -> "";
                }));
            } else if (section == Section.SUMMARY) {
                // 결론은 번호마다 한 줄로 보여 줍니다.
                if (!afterBlank && isNumbered(last.text()) && !isNumbered(plain)) {
                    lines.set(lines.size() - 1, new Line(Kind.TEXT, last.text() + " " + row, ""));
                } else {
                    lines.add(new Line(Kind.TEXT, row, ""));
                }
            } else {
                // 중제목 바로 다음과 질문·답 사이는 띄우지 않습니다.
                if (afterBlank && last != null && last.kind() != Kind.HEADING && section != Section.FAQ) {
                    lines.add(Line.BLANK);
                }
                question = section == Section.FAQ
                        && (QUESTION.matcher(plain).matches() || question && !ANSWER.matcher(plain).matches());
                boolean bold = question || section == Section.INFO && InfoBlock.isLabel(plain);
                lines.add(new Line(bold ? Kind.BOLD : Kind.TEXT, row, ""));
            }
            afterBlank = false;
        }
        return new StyledPost(List.copyOf(lines));
    }

    private static boolean isHeading(String row) {
        return row.startsWith("■") || InfoBlock.isTitle(row) || Ending.isHeading(row);
    }

    private static boolean isNumbered(String row) {
        return NUMBERED.matcher(Emphasis.strip(row)).matches();
    }

    private static Section sectionOf(String heading) {
        if (InfoBlock.isTitle(heading)) {
            return Section.INFO;
        }
        if (!Ending.isHeading(heading)) {
            return Section.BODY;
        }
        if (heading.contains("꿀팁")) {
            return Section.TIPS;
        }
        return heading.contains("3줄 결론") ? Section.SUMMARY : Section.FAQ;
    }
}
