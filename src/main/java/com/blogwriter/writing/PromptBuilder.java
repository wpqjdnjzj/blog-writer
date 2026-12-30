package com.blogwriter.writing;

import com.blogwriter.form.Category;
import com.blogwriter.form.FormField;
import com.blogwriter.form.Memo;
import com.blogwriter.form.Mood;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/** AI 채팅에 붙여넣을 지시문을 만듭니다. */
public class PromptBuilder {

    private static final String MAIN_RULE = "[가장 중요한 규칙: ";
    private static final String RECHECK = "아래 [메모]와 [글]을 비교해서,";
    private static final String INFO_RULE = "- " + InfoBlock.MARK + " 순서에는 다른 말이나 이모지 없이 " + InfoBlock.MARK + "라고만 한 줄 써."
            + " 주소, 영업시간, 전화번호, 주차 안내를 내가 그 자리에 직접 넣을 거니까 본문에 목록으로 다시 쓰지 마.\n";
    private static final String LINE_RULE = "- 휴대폰에서 읽기 편하게 한 줄을 15~30자쯤에서 자연스럽게 끊어 줄을 바꾸고, 2~5줄마다 한 줄을 비워.";

    private static final String EMPHASIS_RULE = "- 강조할 말은 중괄호로 {이렇게} 묶고, 아주 강조할 말은 두 번 겹쳐 {{이렇게}} 묶어. 강조는 %s, 아주 강조는 %s만 해."
            + " 좋았던 점, 꿀팁, 주의할 점처럼 기억하면 좋은 말을 2~15자쯤만 한 줄 안에서 묶어. 금액, 제목, 중제목에는 쓰지 마.";

    /** AI의 답이 아니라 여기서 만든 지시문을 붙여넣은 글인지 알려 줍니다. */
    public static boolean isPrompt(String text) {
        return text.contains(MAIN_RULE) || text.contains(RECHECK);
    }

    /** 메모를 블로그 본문으로 다듬는 지시문입니다. 꿀팁, FAQ, 결론은 본문을 확인한 뒤 ending으로 따로 씁니다. */
    public String writing(Memo memo, Mood mood, String nickname, List<String> keywords) {
        InfoBlock info = InfoBlock.of(memo);
        String prompt = """
                내가 직접 경험하고 적은 메모를 네이버 블로그 글로 다듬어 줘.

                %s메모에 있는 사실만 쓰기]
                - 메모에 없는 이름, 가격, 시간, 숫자, 재료, 서비스, 함께 간 사람, 경험을 새로 만들지 마.
                - 내가 적은 느낌은 표현만 다듬어. 소리, 냄새, 편안함처럼 그럴듯한 장면이나 평가도 메모에 없으면 쓰지 마.
                - 이름, 가격, 주소, 전화번호, 시간은 메모 그대로 옮겨.
                %s%s
                [분위기: %s]
                %s
                %s

                [글 순서]
                %s
                메모에 내용이 없는 순서는 건너뛰어.
                꿀팁, 자주 묻는 질문, 요약은 쓰지 마. 본문을 확인한 다음 따로 쓸 거야.

                [형식]
                - 첫 줄은 "제목: ..."으로 시작하고, 제목은 35자 이내로 써.
                - 중제목은 "■ %s"처럼 한 줄로 써. 도입부에는 중제목을 붙이지 마. #, *, - 같은 마크다운 기호는 쓰지 마.
                %s
                %s
                - 길이는 공백 제외 %s. 짧게 요약하지 말고, 메모에 적은 내용을 하나도 빠뜨리지 말고 한 가지마다 3~5문장으로 풀어 써.
                  왜 좋았는지 이어서 말하고, 앞뒤 내용을 연결하는 문장으로 늘려. 메모에 없는 사실을 더하거나 같은 말을 되풀이해서 늘리지는 마.
                - 완성된 글만 출력하고 설명은 붙이지 마.
                """.formatted(
                MAIN_RULE,
                emptyFieldRule(memo),
                info.isEmpty() ? "" : INFO_RULE,
                mood.getLabel(),
                mood.getTone() + " " + mood.getEmoji(),
                nickname.isBlank() ? "닉네임 없이 시작해." : "글 첫머리에 닉네임(\"" + nickname + "\")을 분위기에 맞게 넣어.",
                order(memo, info),
                headingExample(memo),
                LINE_RULE,
                EMPHASIS_RULE.formatted("중제목마다 한 번쯤", "글 전체에서 한두 번"),
                targetLength(memo));
        if (!keywords.isEmpty()) {
            prompt += """

                    [자연스럽게 넣을 단어]
                    %s
                    - 하나는 제목이나 첫 문단에 넣고, 나머지는 중제목과 본문에 각각 1~2번만 써.
                    - 단어를 나열하지 말고, 문장이 어색해지면 빼.
                    """.formatted(String.join(", ", keywords));
        }
        return prompt + "\n[내 메모]\n" + memo.toLines();
    }

    /** 확인을 마친 본문을 토대로 꿀팁, FAQ, 3줄 결론을 쓰는 지시문입니다. */
    public String ending(String body, Mood mood, List<String> keywords) {
        String prompt = """
                아래 [본문]은 내가 사실을 확인한 네이버 블로그 글이야. 본문 뒤에 이어 붙일 마무리를 써 줘.

                %s본문에 있는 사실만 쓰기]
                - 본문에 없는 이름, 가격, 시간, 숫자, 서비스, 경험을 새로 만들지 마.
                - 주차와 예약이 되는지 안 되는지는 본문과 똑같이 써.
                - 본문은 다시 쓰지 말고 아래 세 부분만 써. 제목은 그대로 옮겨.

                ■ %s
                방문할 사람에게 도움이 되는 내용 3~4가지. 가는 방법, 예약, 맛있게 먹는 방법, 주차처럼 본문에 있는 것만 골라.

                ■ %s
                본문만 보고 답할 수 있는 질문 2~3개. 질문은 "Q. ", 답은 "A. "로 시작해.

                ■ %s
                "1. ", "2. ", "3. "으로 시작하는 문장 세 개. 가장 좋았던 점, 방문하기 좋은 이유, 추천하는 말 순서로 써.
                문장마다 30~45자로 쓰고, 문장 중간에서 줄을 바꾸지 마.

                [분위기: %s]
                %s

                [형식]
                %s
                %s
                - 이모지는 위 제목에 있는 것만 그대로 두고 새로 넣지 마.
                - #, *, - 같은 마크다운 기호는 쓰지 마. 완성된 글만 출력하고 설명은 붙이지 마.
                """.formatted(MAIN_RULE, Ending.TIPS, Ending.FAQ, Ending.SUMMARY, mood.getLabel(), mood.getTone(), LINE_RULE,
                EMPHASIS_RULE.formatted("2~3번", "한 번"));
        List<String> unused = keywords.stream().filter(word -> !body.contains(word)).toList();
        if (!unused.isEmpty()) {
            prompt += """

                    [자연스럽게 넣을 단어]
                    %s
                    - 아직 본문에 없는 단어야. 3줄 결론에 어울리는 것만 한 번씩 넣고, 문장이 어색해지면 빼.
                    """.formatted(String.join(", ", unused));
        }
        return prompt + "\n[본문]\n" + body;
    }

    /** 규칙으로 찾기 어려운 느낌이나 경험을 AI가 메모와 비교하게 하는 지시문입니다. */
    public String recheck(Memo memo, String post) {
        return RECHECK + """
                 글에는 있지만 메모에는 근거가 없는 내용을 모두 찾아 줘.
                이름, 재료, 느낌, 경험, 함께 간 사람, 서비스, 숫자를 특히 꼼꼼히 봐.
                표현만 다듬은 문장은 문제로 보지 마.
                찾은 문장마다 "문장 / 메모에 없는 부분 / 고친 문장" 순서로 정리하고, 없으면 "없음"이라고만 답해.

                [메모]
                """ + memo.toLines() + "\n\n[글]\n" + post;
    }

    private String order(Memo memo, InfoBlock info) {
        List<String> steps = new ArrayList<>();
        steps.add("도입부: 인사 → 무엇을 하러 어디에 다녀왔는지 → 한눈에 보는 좋은 점 → 후기를 참고해 달라는 말");
        if (!info.isEmpty()) {
            steps.add(InfoBlock.MARK);
        }
        steps.addAll(memo.category().getOutline());
        return IntStream.range(0, steps.size())
                .mapToObj(i -> (i + 1) + ". " + steps.get(i))
                .collect(Collectors.joining("\n"));
    }

    /** "연남동 온기국수 방문 후기"처럼 지역과 이름이 들어간 중제목을 예로 보여 줍니다. */
    private String headingExample(Memo memo) {
        String subject = memo.category() == Category.CONTENT ? memo.get("name") : memo.get("area") + " " + memo.get("name");
        return (subject + " " + (memo.category() == Category.CONTENT ? "감상" : "방문 후기")).strip();
    }

    private String emptyFieldRule(Memo memo) {
        List<FormField> empty = memo.emptyFields();
        if (empty.isEmpty()) {
            return "";
        }
        return "- 다음 항목은 메모에 없으니 글에서 언급하지 마: "
                + empty.stream().map(FormField::label).collect(Collectors.joining(", ")) + "\n";
    }

    /** 메모를 적게 쓰면 짧은 글, 많이 쓰면 긴 글이 되도록 메모 양에 맞춥니다. 위치 안내는 따로 넣으므로 세지 않습니다. */
    String targetLength(Memo memo) {
        int length = memo.filledFields().stream()
                .filter(field -> !InfoBlock.contains(field.id()))
                .mapToInt(field -> memo.get(field.id()).replaceAll("\\s", "").length())
                .sum();
        int from = Math.max(300, roundToHundred(length * 3));
        int to = Math.max(500, roundToHundred(length * 4));
        return String.format("%,d~%,d자", from, to);
    }

    private static int roundToHundred(double length) {
        return (int) Math.round(length / 100) * 100;
    }
}
