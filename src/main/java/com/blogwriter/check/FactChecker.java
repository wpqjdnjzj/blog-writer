package com.blogwriter.check;

import com.blogwriter.form.FormField;
import com.blogwriter.form.Memo;
import com.blogwriter.writing.InfoBlock;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 글에 있는 숫자와 주제가 메모에도 있는지, 메뉴와 가격의 짝이 맞는지 규칙으로 비교합니다.
 * 지어낸 메뉴 이름이나 느낌은 규칙으로 찾기 어려우므로 PromptBuilder.recheck로 보완합니다.
 */
public class FactChecker {

    private record Topic(String label, Pattern pattern, String reason) {
    }

    private static final String NOT_IN_MEMO = "메모에 적지 않은 내용입니다.";

    /** AI가 자주 지어내는 주제입니다. "(?<![가-힣])"는 다른 말의 일부(리"뷰", 기"대기")를 제외합니다. */
    private static final List<Topic> TOPICS = List.of(
            topic("주차", "주차|발렛"),
            topic("대기", "웨이팅|오픈런|(?<![가-힣])대기(?!업)|줄을? ?서|기다[렸리]"),
            topic("예약", "예약"),
            topic("포장·배달", "포장(?!마차)|테이크 ?아웃|배달"),
            topic("직원·친절", "사장님|직원|친절"),
            topic("함께 간 사람", "친구(?! ?가 ?[되돼])|남편|아내|와이프|가족|엄마|아빠|부모님|동료|연인|커플|아이(?!스|템|디|돌|폰|패드|라이너|섀도|보리)"),
            topic("혼자 방문", "혼자|혼밥"),
            topic("방문한 요일", "평일|주말|[월화수목금토일]요일"),
            topic("날씨", "날씨|(?<![가-힣])(?:비가?|눈이?) ?(?:오[는던고]|온|왔|내[리렸])|햇살"),
            topic("전망", "전망|야경|(?:오션|시티|한강|마운틴) ?뷰|(?<![가-힣])뷰(?:가|도|는|를|맛집)"),
            topic("좌석", "테라스|루프탑|야외석|단체석|(?<![가-힣])룸(?:이|도|은|을|으로)"),
            topic("편의시설", "와이파이|콘센트|화장실|엘리베이터"),
            topic("반려동물", "반려|애견|강아지|고양이"),
            topic("할인·무료", "할인|이벤트|쿠폰|무료|서비스로"),
            topic("재료·제조 방식", "수제|직접 만[든드]|당일 ?(?:제조|생산)|국내산|국산|유기농|무농약"),
            topic("식단 표시", "글루텐|비건|저당|무설탕|저칼로리"),
            topic("다시 갈 생각", "재방문|또 (?:갈|올|가|오)|다시 (?:갈|올|방문)"),
            topic("비용 부담·협찬", "내돈내산|협찬|제공받|체험단"),
            new Topic("효능", Pattern.compile("건강에|다이어트|면역|피로 ?회복"), "효능은 근거가 필요한 표현입니다."),
            new Topic("과장 표현", Pattern.compile("1위|최고의|유명한|소문난|원조|미슐랭|인생 ?맛집|무조건"), "메모에 없는 과장된 표현입니다."));

    private final NumberReader numberReader = new NumberReader();

    public CheckResult check(String post, Memo memo, List<String> keywords) {
        String allowed = memo.text() + "\n" + String.join("\n", keywords) + "\n" + InfoBlock.of(memo).text();
        List<Mention> mentions = numberReader.read(post);
        List<Finding> findings = new ArrayList<>();
        findings.addAll(findNumbers(mentions, allowed));
        findings.addAll(new PriceChecker(post, mentions, memo, numberReader).findings());
        findings.addAll(findTopics(post, allowed));
        findings.sort(Comparator.comparingInt(finding -> finding.spans().get(0).start()));
        List<KeywordUsage> usages = keywords.stream().map(word -> new KeywordUsage(word, count(post, word), post.length())).toList();
        return new CheckResult(post, findings, findMissing(post, mentions, memo), usages);
    }

    private List<Finding> findNumbers(List<Mention> mentions, String allowed) {
        Set<String> known = keysOf(numberReader.read(allowed));
        Map<String, List<Mention>> unknown = new LinkedHashMap<>();
        for (Mention mention : mentions) {
            if (mention.keys().stream().noneMatch(key -> isKnown(key, known))) {
                unknown.computeIfAbsent(Collections.min(mention.keys()), key -> new ArrayList<>()).add(mention);
            }
        }
        return unknown.entrySet().stream().map(entry -> new Finding(
                entry.getKey(),
                entry.getValue().get(0).text(),
                "메모에 없는 숫자입니다.",
                entry.getValue().stream().map(Mention::text).distinct().toList(),
                entry.getValue().stream().map(m -> new Span(m.start(), m.end())).toList())).toList();
    }

    /** 한쪽에 단위 없이 "3500"이라고만 적었어도 같은 수로 봅니다. */
    private boolean isKnown(String key, Set<String> known) {
        if (known.contains(key)) {
            return true;
        }
        if (key.startsWith("number:")) {
            // 주문 목록에 "막국수 11,000"처럼 "원"을 빼고 적은 가격입니다.
            return known.contains(key.replace("number:", "money:"));
        }
        boolean hasUnit = key.startsWith("money:") || key.startsWith("count:");
        return hasUnit && known.contains("number:" + key.replaceAll("^\\w+:|[^\\d.]+$", ""));
    }

    private List<Finding> findTopics(String post, String allowed) {
        List<Finding> findings = new ArrayList<>();
        for (Topic topic : TOPICS) {
            if (topic.pattern().matcher(allowed).find()) {
                continue;
            }
            List<Span> spans = new ArrayList<>();
            List<String> words = new ArrayList<>();
            Matcher matcher = topic.pattern().matcher(post);
            while (matcher.find()) {
                spans.add(new Span(matcher.start(), matcher.end()));
                if (!words.contains(matcher.group())) {
                    words.add(matcher.group());
                }
            }
            if (!spans.isEmpty()) {
                findings.add(new Finding("topic:" + topic.label(), topic.label(), topic.reason(), words, spans));
            }
        }
        return findings;
    }

    private List<MissingInfo> findMissing(String post, List<Mention> mentions, Memo memo) {
        String flatPost = flatten(post);
        Set<String> postKeys = keysOf(mentions);
        List<MissingInfo> missing = new ArrayList<>();
        for (FormField field : memo.filledFields()) {
            String value = memo.get(field.id());
            boolean lost = switch (field.id()) {
                case "name", "address" -> !flatPost.contains(flatten(value));
                case "main" -> Arrays.stream(value.split(",(?!\\d{3})|[/·]"))
                        .anyMatch(part -> !flatPost.contains(flatten(part)));
                case "price", "hours", "phone" -> numberReader.read(value).stream()
                        .anyMatch(mention -> mention.keys().stream().noneMatch(key -> isKnown(key, postKeys)));
                default -> false;
            };
            if (lost) {
                missing.add(new MissingInfo(field.label(), value));
            }
        }
        return missing;
    }

    private static Topic topic(String label, String regex) {
        return new Topic(label, Pattern.compile(regex), NOT_IN_MEMO);
    }

    private static Set<String> keysOf(List<Mention> mentions) {
        Set<String> keys = new HashSet<>();
        mentions.forEach(mention -> keys.addAll(mention.keys()));
        return keys;
    }

    private static String flatten(String text) {
        return text.toLowerCase().replaceAll("[\\s\\-.,()~]", "");
    }

    private static int count(String text, String word) {
        int count = 0;
        for (int at = text.indexOf(word); at >= 0; at = text.indexOf(word, at + word.length())) {
            count++;
        }
        return count;
    }
}
