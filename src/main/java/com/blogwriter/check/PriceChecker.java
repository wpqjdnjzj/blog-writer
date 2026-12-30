package com.blogwriter.check;

import com.blogwriter.form.Memo;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeSet;
import java.util.function.Function;
import java.util.regex.MatchResult;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * 메뉴와 가격의 짝이 메모와 같은지 봅니다. 메모에 있는 가격이라도 다른 메뉴의 가격이면 찾습니다.
 * 어느 메뉴의 가격인지 분명하지 않으면 후보를 모두 모으고, 그중 하나라도 맞으면 넘어갑니다.
 */
class PriceChecker {

    /** 글에서 찾은 메뉴 이름이나 가격입니다. 둘 중 하나만 있습니다. */
    private record Token(int start, int end, String menu, String price) {
        boolean isMenu() {
            return menu != null;
        }
    }

    private static final Pattern SENTENCE_END = Pattern.compile("[!?\\n]|\\.(?!\\d)");
    private static final Pattern SECTION_START = Pattern.compile("(?m)^\\s*(?:■|#)");
    /** "메밀전은 8,000원", "메밀전(8,000원)", "메밀전 가격은 8,000원"처럼 이름 바로 뒤에 가격이 오는 경우입니다. */
    private static final Pattern MENU_TO_PRICE = Pattern.compile(
            "\\s*(?:은|는|이|가|도|의)?\\s*(?:가격(?:은|이|도)?)?\\s*(?:하나에|한 ?[가-힣]{1,2}에)?\\s*[(:=-]?\\s*(?:딱|단돈)?\\s*");
    /** "8,000원짜리 메밀전"처럼 가격이 이름을 꾸미는 경우입니다. */
    private static final Pattern PRICE_TO_MENU = Pattern.compile("(?:짜리|인|의|하는|에 파는)\\s*");

    /** "궈바로우 16,000원"처럼 한 줄에 이름과 가격만 적은 목록입니다. "가격 16,000원"은 이름이 아니므로 제외합니다. */
    private static final Pattern LIST_NAME = Pattern.compile("(?!.*(?:가격|금액|총|합계))[·\\-\\s]*[가-힣A-Za-z][^\\n.!?,]*[\\s:(]*");
    private static final Pattern LIST_END = Pattern.compile("[)\\s,]*");
    /** "궈바로우 바삭한 중국식 탕수육입니다"처럼 이름 뒤에 설명을 붙인 경우입니다. */
    private static final Pattern DESCRIBED = Pattern.compile("\\S+\\s.*(?:니다|[아어여해예에]요)");

    private final String post;
    private final MenuPrices menuPrices;
    private final String storeName;
    private final TreeSet<Integer> sentenceStarts;
    private final TreeSet<Integer> sectionStarts;
    private final Map<String, Finding> findings = new LinkedHashMap<>();

    PriceChecker(String post, List<Mention> mentions, Memo memo, NumberReader numberReader) {
        this.post = post;
        this.menuPrices = new MenuPrices(memo, numberReader);
        this.storeName = memo.get("name");
        this.sentenceStarts = positions(SENTENCE_END, MatchResult::end);
        this.sentenceStarts.add(0);
        this.sectionStarts = positions(SECTION_START, MatchResult::start);
        checkAll(findTokens(mentions));
    }

    List<Finding> findings() {
        return List.copyOf(findings.values());
    }

    private void checkAll(List<Token> tokens) {
        List<Token> rest = new ArrayList<>(tokens);
        for (int i = 0; i + 1 < tokens.size(); i++) {
            Token price = tokens.get(i);
            Token menu = tokens.get(i + 1);
            if (!price.isMenu() && menu.isMenu() && between(price, menu, PRICE_TO_MENU)) {
                check(price, List.of(menu));
                rest.remove(price);
            }
        }
        rest.stream()
                .collect(Collectors.groupingBy(this::sentenceOf, LinkedHashMap::new, Collectors.toList()))
                .values()
                .forEach(sentence -> checkSentence(sentence, tokens));
    }

    /** 한 문장을 "이름들, 가격들" 묶음으로 끊어 가며 짝짓습니다. */
    private void checkSentence(List<Token> sentence, List<Token> all) {
        int at = 0;
        while (at < sentence.size()) {
            int firstPrice = skip(sentence, at, true);
            int next = skip(sentence, firstPrice, false);
            List<Token> menus = distinct(sentence.subList(at, firstPrice));
            List<Token> prices = sentence.subList(firstPrice, next);
            if (prices.isEmpty()) {
                return;
            }
            if (menus.size() > 1 && menus.size() == prices.size()) {
                // "막국수와 메밀전은 각각 11,000원, 8,000원"
                for (int i = 0; i < menus.size(); i++) {
                    check(prices.get(i), List.of(menus.get(i)));
                }
            } else {
                check(prices.get(0), candidates(sentence, at, firstPrice, next, all));
            }
            at = next;
        }
    }

    /** 가격 하나가 어느 메뉴의 것인지 후보를 고릅니다. */
    private List<Token> candidates(List<Token> sentence, int at, int firstPrice, int next, List<Token> all) {
        Token price = sentence.get(firstPrice);
        if (firstPrice > at && between(sentence.get(firstPrice - 1), price, MENU_TO_PRICE)) {
            return List.of(sentence.get(firstPrice - 1));
        }
        List<Token> candidates = new ArrayList<>(sentence.subList(at, firstPrice));
        if (candidates.isEmpty() && isListedAlone(price)) {
            return List.of();
        }
        if (candidates.isEmpty()) {
            // "김치찌개를 먹었어요. 가격은 9,000원이에요."처럼 이름이 앞 문장에 있으면 같은 소제목 안에서 찾습니다.
            int section = sectionStart(price.start());
            all.stream().filter(token -> token.isMenu() && token.start() >= section && token.start() < price.start())
                    .forEach(candidates::add);
        }
        if (skip(sentence, next, true) == sentence.size()) {
            // "막국수를 먹고 8,000원에 메밀전을 추가했어요"의 메밀전입니다.
            candidates.addAll(sentence.subList(next, sentence.size()));
        }
        return candidates;
    }

    /** 메모에 없는 이름으로 적은 목록 한 줄이면 앞 문장의 메뉴와 상관없는 가격입니다. */
    private boolean isListedAlone(Token price) {
        int lineStart = post.lastIndexOf('\n', price.start()) + 1;
        int lineEnd = post.indexOf('\n', price.end());
        return LIST_NAME.matcher(post.substring(lineStart, price.start())).matches()
                && LIST_END.matcher(post.substring(price.end(), lineEnd < 0 ? post.length() : lineEnd)).matches();
    }

    private void check(Token price, List<Token> candidates) {
        Optional<String> owner = menuPrices.ownerOf(price.price());
        if (owner.isEmpty() || candidates.isEmpty()
                || candidates.stream().anyMatch(menu -> menuPrices.has(menu.menu(), price.price()))) {
            return;
        }
        String menu = candidates.get(0).menu();
        String word = post.substring(price.start(), price.end());
        String id = "price:" + menu + ":" + price.price();
        Finding found = findings.get(id);
        List<String> words = new ArrayList<>(found == null ? List.of() : found.words());
        List<Span> spans = new ArrayList<>(found == null ? List.of() : found.spans());
        if (!words.contains(word)) {
            words.add(word);
        }
        spans.add(new Span(price.start(), price.end()));
        findings.put(id, new Finding(id, menu,
                "글에서는 '" + menu + "'의 가격이지만, 메모에서는 '" + owner.get() + "'의 가격입니다.", words, spans));
    }

    private List<Token> findTokens(List<Mention> mentions) {
        List<Token> tokens = new ArrayList<>();
        for (Mention mention : mentions) {
            // 주문 목록에서는 "막국수 11,000"처럼 "원"을 빼고 적기도 합니다.
            mention.keys().stream().filter(key -> key.matches("money:.+|number:\\d{4,}"))
                    .forEach(key -> tokens.add(new Token(mention.start(), mention.end(), null, key.replace("number:", "money:"))));
        }
        Map<String, String> words = menuWords();
        if (!words.isEmpty()) {
            // 긴 이름부터 찾아 "비빔국수"를 "국수"로 읽지 않게 하고, 띄어쓰기는 달라도 같은 이름으로 봅니다.
            String names = words.keySet().stream()
                    .sorted(Comparator.comparingInt(String::length).reversed())
                    .map(PriceChecker::looseRegex)
                    .collect(Collectors.joining("|"));
            Matcher matcher = Pattern.compile("(?<![가-힣A-Za-z0-9])(?:" + names + ")").matcher(post);
            while (matcher.find()) {
                String menu = words.get(squeeze(matcher.group()));
                if (!menu.isEmpty()) {
                    tokens.add(new Token(matcher.start(), matcher.end(), menu, null));
                }
            }
        }
        tokens.sort(Comparator.comparingInt(Token::start));
        return tokens;
    }

    /** 글에 쓰일 수 있는 이름과 원래 메뉴 이름입니다. "들기름 막국수"는 "막국수"로 줄여 써도 찾습니다. */
    private Map<String, String> menuWords() {
        Map<String, String> words = new LinkedHashMap<>();
        Map<String, List<String>> shorts = menuPrices.names().stream()
                .filter(name -> name.contains(" "))
                .collect(Collectors.groupingBy(name -> name.substring(name.lastIndexOf(' ') + 1)));
        shorts.forEach((word, names) -> {
            if (word.length() >= 2 && names.size() == 1) {
                words.put(word, names.get(0));
            }
        });
        menuPrices.names().stream().filter(name -> DESCRIBED.matcher(name).matches()).forEach(name -> {
            for (int at = name.indexOf(' '); at >= 0; at = name.indexOf(' ', at + 1)) {
                if (at >= 2) {
                    words.putIfAbsent(squeeze(name.substring(0, at)), name);
                }
            }
        });
        // 가게 이름에 든 메뉴 이름은 메뉴로 보지 않습니다.
        words.put(squeeze(storeName), "");
        menuPrices.names().forEach(name -> words.put(squeeze(name), name));
        words.remove("");
        return words;
    }

    private static String looseRegex(String word) {
        return word.codePoints().mapToObj(c -> Pattern.quote(Character.toString(c))).collect(Collectors.joining(" ?"));
    }

    private static String squeeze(String text) {
        return text.replaceAll("\\s", "");
    }

    /** from부터 메뉴(또는 가격)가 이어지는 동안 건너뛴 위치입니다. */
    private static int skip(List<Token> tokens, int from, boolean menu) {
        int at = from;
        while (at < tokens.size() && tokens.get(at).isMenu() == menu) {
            at++;
        }
        return at;
    }

    private static List<Token> distinct(List<Token> menus) {
        return List.copyOf(menus.stream()
                .collect(Collectors.toMap(Token::menu, token -> token, (first, second) -> first, LinkedHashMap::new))
                .values());
    }

    private boolean between(Token left, Token right, Pattern pattern) {
        return pattern.matcher(post.substring(left.end(), right.start())).matches();
    }

    private TreeSet<Integer> positions(Pattern pattern, Function<MatchResult, Integer> position) {
        return pattern.matcher(post).results().map(position).collect(Collectors.toCollection(TreeSet::new));
    }

    /** 토큰이 있는 문장의 시작 위치입니다. */
    private int sentenceOf(Token token) {
        return sentenceStarts.floor(token.start());
    }

    /** 소제목이 없는 글은 문단의 처음을 돌려줍니다. */
    private int sectionStart(int at) {
        Integer section = sectionStarts.floor(at);
        return section != null ? section : Math.max(0, post.lastIndexOf("\n\n", at));
    }
}
