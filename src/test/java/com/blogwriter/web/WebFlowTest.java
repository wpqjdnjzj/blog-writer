package com.blogwriter.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.blogwriter.DevServer;
import com.blogwriter.form.Category;
import java.net.CookieManager;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import org.apache.catalina.startup.Tomcat;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/** 내장 Tomcat을 켜고 실제 화면을 요청합니다. 테스트마다 새 세션을 씁니다. */
class WebFlowTest {

    private static final Pattern BACKUP = Pattern.compile("<input type=\"hidden\" name=\"([^\"]+)\" value=\"([^\"]*)\">");

    private static Tomcat tomcat;
    private static String base;

    private final HttpClient client = HttpClient.newBuilder()
            .cookieHandler(new CookieManager())
            .followRedirects(HttpClient.Redirect.NORMAL)
            .build();

    @BeforeAll
    static void startServer() throws Exception {
        tomcat = DevServer.start(0);
        base = "http://localhost:" + tomcat.getConnector().getLocalPort();
    }

    @AfterAll
    static void stopServer() throws Exception {
        tomcat.stop();
        tomcat.destroy();
    }

    private HttpResponse<String> get(String path) throws Exception {
        return client.send(HttpRequest.newBuilder(URI.create(base + path)).build(), HttpResponse.BodyHandlers.ofString());
    }

    /** 이름과 값을 번갈아 받습니다. */
    private HttpResponse<String> post(String path, String... pairs) throws Exception {
        String body = IntStream.range(0, pairs.length / 2)
                .mapToObj(i -> pairs[i * 2] + "=" + URLEncoder.encode(pairs[i * 2 + 1], StandardCharsets.UTF_8))
                .collect(Collectors.joining("&"));
        return client.send(HttpRequest.newBuilder(URI.create(base + path))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(body)).build(), HttpResponse.BodyHandlers.ofString());
    }

    @Test
    void 메모부터_사실_확인까지_이어진다() throws Exception {
        assertTrue(get("/memo?category=CAFE").body().contains("카페 이름"));
        HttpResponse<String> prompt = post("/memo", "name", "느린오후", "area", "연남동", "main", "밤 라떼", "price", "6,500원");
        assertEquals("/prompt", prompt.uri().getPath());
        assertTrue(prompt.body().contains("- 카페 이름: 느린오후"), prompt.body());

        String chosen = post("/prompt", "mood", "CALM", "keyword", "연남동 카페", "custom", "조용한 카페").body();
        assertTrue(chosen.contains("연남동 카페, 조용한 카페") && chosen.contains("[분위기: 잔잔한 일기처럼]"), chosen);

        String checked = post("/check", "post", "제목: 느린오후\r\n\r\n밤 라떼는 7,000원이고 주차도 돼요.").body();
        assertTrue(checked.contains("2가지") && checked.contains("<mark>7,000원</mark>") && checked.contains("<mark>주차</mark>"), checked);

        String confirmed = post("/check", "post", "제목: 느린오후\n\n밤 라떼는 6,500원이고 주차도 돼요.", "confirm", "topic:주차").body();
        assertTrue(confirmed.contains("규칙으로 찾을 수 있는 문제는 없습니다"), confirmed);
    }

    @Test
    void 위치와_주차_안내가_도입부_다음에_들어가고_오류로_찾지_않는다() throws Exception {
        String form = get("/memo?category=CAFE").body();
        assertTrue(form.indexOf("위치 및 주차정보") < form.indexOf("음료나 디저트 이름") && form.contains("찾아오시는 길"));
        String prompt = post("/memo", "name", "느린오후", "area", "연남동", "main", "밤 라떼",
                "hours", "영업시간\r\n매일\r\n17:00 - 다음 날 02:00\r\n01:00 라스트오더", "freeParking", "불가").body();
        assertTrue(prompt.contains("자동으로 들어갑니다"), prompt);
        String checked = post("/check", "post", "안녕하세요!\r\n\r\n[위치 정보]\r\n\r\n■ 밤 라떼\r\n고소해요.").body();
        assertTrue(checked.contains("안녕하세요!\n\n느린오후 위치 및 주차정보\n\n⏰영업시간\n매일 17:00 - 다음 날 02:00\n"
                + "01:00 라스트오더\n🚗무료주차\n불가\n\n■ 밤 라떼"), checked);
        assertTrue(checked.contains("규칙으로 찾을 수 있는 문제는 없습니다") && !checked.contains("다르게 적힌 메모"), checked);
    }

    @Test
    void 본문을_확인한_다음_마무리를_붙인다() throws Exception {
        assertEquals("/", get("/ending").uri().getPath());
        post("/", "action", "sample");
        String ending = get("/ending").body();
        assertTrue(ending.contains("<strong>4가지</strong>") && ending.contains("[본문]") && ending.contains("온기국수 위치 및 이용정보"), ending);

        HttpResponse<String> checked = post("/ending", "ending",
                "■ 3줄 결론\r\n1. 면이 쫄깃해요.\r\n2. 만 원이에요.\r\n3. 또 가고 싶어요.</textarea><script>alert()</script>");
        assertEquals("/check", checked.uri().getPath());
        assertTrue(checked.body().contains("5가지") && checked.body().contains("<mark>만 원</mark>"), checked.body());
        assertFalse(checked.body().contains("<script>alert"));

        String again = post("/ending", "ending", "■ 3줄 결론\n1. 조용해요.").body();
        assertTrue(again.contains("4가지") && !again.contains("만 원이에요") && again.contains("마무리 다시 쓰기"), again);
        assertTrue(get("/ending").body().contains("새 마무리로 바꾸고 확인하기"));
        assertEquals("/ending", post("/ending", "ending", " ").uri().getPath());
    }

    @Test
    void 확인한_글에_디자인을_입혀_보여_준다() throws Exception {
        assertEquals("/", get("/design").uri().getPath());
        get("/memo?category=RESTAURANT");
        post("/memo", "name", "온기국수", "area", "연남동", "phone", "02-000-0000");
        assertEquals("/check", get("/design").uri().getPath());

        post("/check", "post", "제목: 연남동 온기국수\n\n안녕하세요!\n\n■ <b>막국수\n쫄깃해요. 주차도 돼요.");
        String plain = get("/design").body();
        assertTrue(plain.contains("<strong>1가지</strong>") && plain.contains("마무리 쓰기로"), plain);

        post("/ending", "ending", "■ 자주 물어볼 것 같은 질문 (FAQ) 🔎\nQ. 맛있나요? 😋\nA. 네!");
        String design = get("/design").body();
        assertTrue(design.contains("<p class=\"heading faq\"><span>자주 물어볼 것 같은 질문 (FAQ) 🔎</span></p>"), design);
        assertTrue(design.contains("<p class=\"question\"><span>Q. 맛있나요?</span></p>") && design.contains("<p class=\"text\"><span>A. 네!</span></p>"), design);
        assertTrue(design.contains("<p class=\"heading\"><span>온기국수 위치 및 이용정보</span>") && design.contains("<p class=\"label\"><span>📞전화번호</span>"), design);
        assertTrue(design.contains("<p class=\"heading\"><span>&lt;b&gt;막국수</span>") && !design.contains("마무리 쓰기로"), design);
        assertTrue(design.contains("<p class=\"blank\"><span>&nbsp;</span></p>") && !design.contains("style=\""), "모양은 CSS 파일에만 적습니다.");
        assertTrue(design.contains("/css/post.css") && get("/css/post.css").body().contains(".post .faq span"));
        assertTrue(get("/check").body().contains("다음: 디자인 입히기"));
    }

    @Test
    void AI의_답_대신_지시문을_붙여넣으면_저장하지_않고_알려_준다() throws Exception {
        String notice = "AI에게 줄 지시문이 들어 있어 저장하지 않았습니다";
        get("/memo?category=RESTAURANT");
        String prompt = promptIn(post("/memo", "name", "온기국수", "area", "연남동", "phone", "02-000-0000").body());
        HttpResponse<String> response = post("/check", "post", prompt);
        assertEquals(400, response.statusCode());
        assertTrue(response.body().contains(notice) && !response.body().contains("가장 중요한 규칙"), response.body());
        assertFalse(get("/check").body().contains("온기국수 위치 및"));

        post("/check", "post", "안녕하세요!\n\n■ 막국수\n쫄깃해요.");
        String endingPrompt = promptIn(get("/ending").body());
        response = post("/ending", "ending", endingPrompt);
        assertEquals(400, response.statusCode());
        assertTrue(response.body().contains(notice), response.body());
        String checked = get("/check").body();
        assertTrue(checked.contains("쫄깃해요.") && !checked.contains("가장 중요한 규칙") && !checked.contains(notice), checked);
    }

    private static String promptIn(String page) {
        int start = page.indexOf('>', page.indexOf("<textarea id=\"prompt\"")) + 1;
        return page.substring(start, page.indexOf("</textarea>", start)).replace("&#034;", "\"").replace("&#039;", "'");
    }

    @Test
    void 필수_칸이_비면_적은_내용을_남기고_다시_묻는다() throws Exception {
        get("/memo?category=RESTAURANT");
        HttpResponse<String> response = post("/memo", "name", "온기국수");
        assertEquals(400, response.statusCode());
        assertTrue(response.body().contains("필수 칸을 적어 주세요") && response.body().contains("value=\"온기국수\""));
        assertEquals("/memo", get("/check").uri().getPath());
    }

    @Test
    void 카테고리를_고르지_않으면_첫_화면으로_간다() throws Exception {
        for (String path : new String[] {"/memo", "/prompt", "/check", "/ending", "/design", "/memo?category=WRONG"}) {
            assertEquals("/", get(path).uri().getPath(), path);
        }
        assertEquals("/", post("/memo", "name", "온기국수").uri().getPath());
        post("/prompt", "mood", "WRONG");
        post("/check");
    }

    @Test
    void 입력한_HTML은_그대로_글자로_보인다() throws Exception {
        String attack = "\"><script>alert(1)</script>";
        get("/memo?category=RESTAURANT");
        String pages = post("/memo", "name", attack, "area", attack, "review", "</textarea>" + attack, "nickname", attack).body()
                + get("/memo").body() + get("/").body()
                + post("/prompt", "mood", "PLAIN", "custom", attack).body()
                + post("/check", "post", "제목: " + attack + "\n</textarea>" + attack + " 주차").body();
        assertFalse(pages.contains("<script>alert"), "이스케이프하지 않은 곳이 있습니다.");
        assertTrue(pages.contains("&lt;script&gt;alert(1)"));
    }

    @Test
    void 메뉴끼리_바뀐_가격을_알리고_메뉴_이름은_글자로_보인다() throws Exception {
        get("/memo?category=RESTAURANT");
        post("/memo", "name", "온기국수", "area", "연남동", "main", "막국수<b>맛", "price", "11,000원", "side", "메밀전 8,000원");
        String body = post("/check", "post", "막국수<b>맛은 8,000원, 메밀전은 11,000원이에요.").body();
        assertTrue(body.contains("2가지") && body.contains("메모에서는 &#039;메밀전&#039;의 가격입니다."), body);
        assertTrue(body.contains("&#039;막국수&lt;b&gt;맛&#039;의 가격입니다.") && !body.contains("막국수<b>"), body);
    }

    @Test
    void 예시는_일부러_넣은_오류_네_가지를_찾는다() throws Exception {
        String body = post("/", "action", "sample").body();
        assertTrue(body.contains("4가지"), body);
        for (String word : new String[] {"동료", "12,000원", "국내산", "주차"}) {
            assertTrue(body.contains("<mark>" + word + "</mark>"), word);
        }
        assertFalse(post("/", "action", "reset").body().contains("쓰던 글이 있습니다"));
    }

    @Test
    void 서버에서_글이_사라져도_브라우저에_맡겨_둔_글로_되살린다() throws Exception {
        get("/memo?category=RESTAURANT");
        post("/memo", "nickname", "하루", "name", "온기국수", "area", "연남동", "main", "막국수", "price", "11,000원", "parking", "없어요",
                "review", "\"쫄깃\"하고\n<b>진해요</b> & 좋아요");
        post("/prompt", "mood", "CALM", "keyword", "연남동 맛집", "custom", "혼밥 국수");
        post("/check", "post", "제목: 온기국수\n\n[위치 정보]\n\n■ 후기\n친구와 갔어요.", "confirm", "topic:함께 간 사람");
        String[] saved = backup(post("/ending", "ending", "■ 3줄 결론\n1. 좋아요.").body());
        String[] paths = {"/", "/memo", "/prompt", "/check", "/ending", "/design"};
        List<String> before = new ArrayList<>();
        for (String path : paths) {
            before.add(get(path).body());
        }

        WebFlowTest restarted = new WebFlowTest();
        assertEquals("/", restarted.get("/design").uri().getPath(), "새 세션에는 글이 없어야 합니다.");
        HttpResponse<String> resumed = restarted.post("/", saved);
        assertEquals(204, resumed.statusCode());
        for (int i = 0; i < paths.length; i++) {
            assertEquals(withoutBackup(before.get(i)), withoutBackup(restarted.get(paths[i]).body()), paths[i]);
        }

        restarted.post("/memo", "name", "새 가게", "area", "성수동");
        restarted.post("/", saved);
        assertTrue(restarted.get("/memo").body().contains("새 가게"), "서버에 글이 있으면 맡겨 둔 글로 덮지 않습니다.");
    }

    @Test
    void 맡겨_둔_글이_이상하면_받지_않는다() throws Exception {
        assertEquals(204, post("/", "action", "resume").statusCode());
        assertEquals(204, post("/", "action", "resume", "category", "WRONG", "post", "글").statusCode());
        assertFalse(get("/").body().contains("쓰던 글이 있습니다"));

        post("/", "action", "resume", "category", "RESTAURANT", "mood", "WRONG", "value.name", "가".repeat(5_000), "value.area", "연남동",
                "value.hack", "모르는 항목", "keyword", "나".repeat(500), "post", "\"><script>alert(1)</script>", "placedInfo", "글에 없는 안내");
        String body = get("/memo").body() + get("/prompt").body() + get("/check").body();
        assertTrue(body.contains("가".repeat(3_000)) && !body.contains("가".repeat(3_001)));
        assertFalse(body.contains("모르는 항목") || body.contains("나나") || body.contains("글에 없는 안내") || body.contains("<script>alert"));
    }

    /** 화면에 숨겨 둔 보관 내용을 이름과 값을 번갈아 돌려줍니다. */
    private static String[] backup(String html) {
        return Stream.concat(Stream.of("action", "resume"), BACKUP.matcher(html).results()
                .flatMap(item -> Stream.of(item.group(1), item.group(2).replace("&lt;", "<").replace("&gt;", ">")
                        .replace("&#034;", "\"").replace("&#039;", "'").replace("&amp;", "&")))).toArray(String[]::new);
    }

    private static String withoutBackup(String html) {
        return BACKUP.matcher(html).replaceAll("");
    }

    @Test
    void 모든_카테고리의_메모_화면이_열린다() throws Exception {
        for (Category category : Category.values()) {
            HttpResponse<String> response = get("/memo?category=" + category.name());
            assertEquals(200, response.statusCode(), category.name());
            assertTrue(response.body().contains(category.getLabel() + " 메모"));
        }
    }

    @Test
    void 없는_주소는_안내_화면을_보여_준다() throws Exception {
        HttpResponse<String> response = get("/nothing");
        assertEquals(404, response.statusCode());
        assertTrue(response.body().contains("찾을 수 없는 주소입니다"), response.body());
    }
}
