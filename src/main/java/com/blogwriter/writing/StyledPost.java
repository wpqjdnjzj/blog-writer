package com.blogwriter.writing;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/** 본문을 디자인할 수 있도록 줄마다 역할을 정한 것입니다. 역할에 맞는 모양은 css/post.css에 있습니다. */
public record StyledPost(List<Line> lines) {

    public enum Kind { HEADING, LABEL, QUESTION, TEXT, BLANK }

    /** highlight는 형광펜을 칠할 꿀팁, FAQ, 3줄 결론의 제목에만 있습니다. 다른 줄에서는 비어 있습니다. */
    public record Line(Kind kind, String text, String highlight) {

        private static final Line BLANK = new Line(Kind.BLANK, "", "");

        /** CSS 클래스 이름입니다. 예: "heading faq" */
        public String getStyle() {
            return (kind.name().toLowerCase(Locale.ROOT) + " " + highlight).strip();
        }
    }

    private enum Section { BODY, INFO, TIPS, FAQ, SUMMARY }

    private static final Pattern QUESTION = Pattern.compile("^Q\\s*\\d*\\s*[.:)].*");
    private static final Pattern ANSWER = Pattern.compile("^A\\s*\\d*\\s*[.:)].*");
    private static final Pattern NUMBERED = Pattern.compile("^\\d{1,2}[.)].*");

    /** Post로 제목을 떼어 낸 본문을 받습니다. */
    public static StyledPost of(String body) {
        List<Line> lines = new ArrayList<>();
        Section section = Section.BODY;
        boolean question = false;
        boolean afterBlank = false;
        for (String row : body.lines().map(String::strip).toList()) {
            if (row.isEmpty()) {
                question = false;
                afterBlank = true;
                continue;
            }
            Line last = lines.isEmpty() ? null : lines.getLast();
            if (isHeading(row)) {
                section = sectionOf(row);
                if (last != null) {
                    lines.add(Line.BLANK);
                    lines.add(Line.BLANK);
                }
                lines.add(new Line(Kind.HEADING, row.replaceFirst("^■\\s*", ""), switch (section) {
                    case TIPS -> "tips";
                    case FAQ -> "faq";
                    case SUMMARY -> "summary";
                    case BODY, INFO -> "";
                }));
            } else if (section == Section.SUMMARY) {
                // 결론은 번호마다 한 줄로 보여 줍니다.
                if (!afterBlank && NUMBERED.matcher(last.text()).matches() && !NUMBERED.matcher(row).matches()) {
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
                        && (QUESTION.matcher(row).matches() || question && !ANSWER.matcher(row).matches());
                boolean label = section == Section.INFO && InfoBlock.isLabel(row);
                lines.add(new Line(question ? Kind.QUESTION : label ? Kind.LABEL : Kind.TEXT, row, ""));
            }
            afterBlank = false;
        }
        return new StyledPost(List.copyOf(lines));
    }

    private static boolean isHeading(String row) {
        return row.startsWith("■") || InfoBlock.isTitle(row) || Ending.isHeading(row);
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
