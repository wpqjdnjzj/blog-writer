package com.blogwriter.check;

import com.blogwriter.form.Memo;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Pattern;

/** 메모에 적은 메뉴별 가격입니다. 가격을 적지 않은 메뉴도 이름은 담아 둡니다. */
class MenuPrices {

    /** 가격의 쉼표(11,000원)는 나누지 않습니다. */
    private static final Pattern SEPARATOR = Pattern.compile(",(?!\\d{3})|[/·+\\n]");
    private static final Pattern EDGE = Pattern.compile("^[^가-힣A-Za-z0-9]+|[^가-힣A-Za-z0-9]+$");
    /** "메밀전 2개", "만두 각", "메밀전은"에서 이름이 아닌 뒷부분입니다. */
    private static final Pattern TAIL = Pattern.compile("\\s*\\d+\\s*(?:개|잔|인분|조각|접시|판|병)$|\\s+각각?$|(?<=[가-힣]{2})[은는]$");

    private final NumberReader numberReader;
    private final Map<String, Set<String>> prices = new LinkedHashMap<>();

    MenuPrices(Memo memo, NumberReader numberReader) {
        this.numberReader = numberReader;
        List<String> main = addEntries(memo.get("main"));
        addEntries(memo.get("side"));
        addEntries(memo.get("priceList"));
        addMainPrices(main, memo.get("price"));
    }

    Set<String> names() {
        return prices.keySet();
    }

    boolean has(String name, String price) {
        return prices.get(name).contains(price);
    }

    Optional<String> ownerOf(String price) {
        return names().stream().filter(name -> has(name, price)).findFirst();
    }

    /** "메밀전 8,000원, 만두 5,000원"처럼 이름 뒤에 가격을 적은 칸을 읽고, 찾은 이름을 돌려줍니다. */
    private List<String> addEntries(String text) {
        List<String> found = new ArrayList<>();
        int at = 0;
        for (Mention mention : priceMentions(text)) {
            for (String name : names(text.substring(at, mention.start()))) {
                add(name, priceOf(mention));
                found.add(name);
            }
            at = mention.end();
        }
        if (at == 0) {
            found.addAll(names(text));
            found.forEach(name -> prices.computeIfAbsent(name, key -> new LinkedHashSet<>()));
        }
        return found;
    }

    /** 이름과 가격의 개수가 같으면 순서대로 짝짓고, 다르면 어느 메뉴의 가격인지 모르므로 모두의 가격으로 봅니다. */
    private void addMainPrices(List<String> main, String text) {
        if (main.stream().anyMatch(text::contains)) {
            addEntries(text);
            return;
        }
        List<Mention> mentions = priceMentions(text);
        for (int i = 0; i < main.size(); i++) {
            List<Mention> own = main.size() == mentions.size() ? List.of(mentions.get(i)) : mentions;
            for (Mention mention : own) {
                add(main.get(i), priceOf(mention));
            }
        }
    }

    private void add(String name, String price) {
        prices.computeIfAbsent(name, key -> new LinkedHashSet<>()).add(price);
    }

    /** 한 글자 이름은 다른 말의 일부와 구별하기 어려워 뺍니다. */
    private static List<String> names(String text) {
        return Arrays.stream(SEPARATOR.split(text))
                .map(part -> EDGE.matcher(part).replaceAll(""))
                .map(part -> TAIL.matcher(part).replaceFirst(""))
                .filter(name -> name.length() >= 2)
                .toList();
    }

    /** 단위 없이 "8000"이라고만 적은 가격도 읽습니다. */
    private List<Mention> priceMentions(String text) {
        List<Mention> mentions = numberReader.read(text);
        List<Mention> money = withKey(mentions, "money:.+");
        return money.isEmpty() ? withKey(mentions, "number:\\d{3,}") : money;
    }

    private static List<Mention> withKey(List<Mention> mentions, String regex) {
        return mentions.stream().filter(mention -> mention.keys().stream().anyMatch(key -> key.matches(regex))).toList();
    }

    private static String priceOf(Mention mention) {
        return mention.keys().iterator().next().replace("number:", "money:");
    }
}
