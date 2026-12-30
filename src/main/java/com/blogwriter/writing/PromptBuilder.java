package com.blogwriter.writing;

import com.blogwriter.form.FormField;
import com.blogwriter.form.Memo;
import com.blogwriter.form.Mood;
import java.util.List;
import java.util.stream.Collectors;

/** AI 채팅에 붙여넣을 지시문을 만듭니다. */
public class PromptBuilder {

    private static final String INFO_RULE = "- 도입부가 끝나면 한 줄에 " + InfoBlock.MARK + "라고만 써."
            + " 주소, 영업시간, 전화번호, 주차 안내를 내가 그 자리에 직접 넣을 거니까 본문에 목록으로 다시 쓰지 마.\n";

    /** 메모를 블로그 글로 다듬는 지시문입니다. */
    public String writing(Memo memo, Mood mood, String nickname, List<String> keywords) {
        InfoBlock info = InfoBlock.of(memo);
        String prompt = """
                내가 직접 경험하고 적은 메모를 네이버 블로그 글로 다듬어 줘.

                [가장 중요한 규칙: 메모에 있는 사실만 쓰기]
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

                [형식]
                - 첫 줄은 "제목: ..."으로 시작하고, 제목은 35자 이내로 써.
                - 중제목은 "■ 중제목"처럼 한 줄로 써. #, *, - 같은 마크다운 기호는 쓰지 마.
                - 한 문단은 2~3문장으로 나눠.
                - 길이는 공백 제외 %s 정도. 채울 내용이 없으면 더 짧아도 돼.
                - 완성된 글만 출력하고 설명은 붙이지 마.
                """.formatted(
                emptyFieldRule(memo),
                info.isEmpty() ? "" : INFO_RULE,
                mood.getLabel(),
                mood.getGuide(),
                nickname.isBlank() ? "닉네임 없이 시작해." : "글 첫머리에 닉네임(\"" + nickname + "\")을 분위기에 맞게 넣어.",
                "도입부 → " + (info.isEmpty() ? "" : InfoBlock.MARK + " → ") + String.join(" → ", memo.category().getOutline()),
                targetLength(memo));
        if (!keywords.isEmpty()) {
            prompt += """

                    [자연스럽게 넣을 단어]
                    %s
                    - 하나는 제목이나 첫 문단에 넣고, 나머지는 글 전체에 각각 1~2번만 써.
                    - 단어를 나열하지 말고, 문장이 어색해지면 빼.
                    """.formatted(String.join(", ", keywords));
        }
        return prompt + "\n[내 메모]\n" + memo.toLines();
    }

    /** 규칙으로 찾기 어려운 느낌이나 경험을 AI가 메모와 비교하게 하는 지시문입니다. */
    public String recheck(Memo memo, String post) {
        return """
                아래 [메모]와 [글]을 비교해서, 글에는 있지만 메모에는 근거가 없는 내용을 모두 찾아 줘.
                이름, 재료, 느낌, 경험, 함께 간 사람, 서비스, 숫자를 특히 꼼꼼히 봐.
                표현만 다듬은 문장은 문제로 보지 마.
                찾은 문장마다 "문장 / 메모에 없는 부분 / 고친 문장" 순서로 정리하고, 없으면 "없음"이라고만 답해.

                [메모]
                """ + memo.toLines() + "\n\n[글]\n" + post;
    }

    private String emptyFieldRule(Memo memo) {
        List<FormField> empty = memo.emptyFields();
        if (empty.isEmpty()) {
            return "";
        }
        return "- 다음 항목은 메모에 없으니 글에서 언급하지 마: "
                + empty.stream().map(FormField::label).collect(Collectors.joining(", ")) + "\n";
    }

    /** 메모가 적은데 긴 글을 요구하면 AI가 내용을 지어내므로 메모 양에 맞춥니다. */
    String targetLength(Memo memo) {
        int length = memo.text().replaceAll("\\s", "").length();
        if (length < 120) {
            return "400~700자";
        }
        return length < 300 ? "700~1,000자" : "1,000~1,500자";
    }
}
