package com.blogwriter.web;

import com.blogwriter.form.Category;
import com.blogwriter.form.FormCatalog;
import com.blogwriter.form.FormField;
import com.blogwriter.form.Mood;
import jakarta.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

/**
 * 쓰던 글을 브라우저에 맡겨 두었다가 되살립니다. 무료 서버는 쓰지 않으면 꺼지고, 그때 세션이 사라지기 때문입니다.
 * 브라우저가 돌려준 값은 화면에서 입력한 값과 똑같이 길이를 자르고 아는 항목만 받습니다.
 */
final class DraftBackup {

    /** 위치 안내와 마무리를 붙인 글은 붙여넣을 때보다 길어질 수 있습니다. */
    private static final int MAX_POST = 40_000;
    private static final int MAX_CONFIRMED = 200;
    /** 추천 단어는 가게 이름과 메뉴로 만들어 직접 넣는 단어보다 길 수 있습니다. */
    private static final int MAX_KEYWORD = 200;

    private static final String VALUE = "value.";

    /** 브라우저가 보관할 항목 하나입니다. 화면의 숨긴 입력 칸이 됩니다. */
    public record Item(String name, String value) {
    }

    private DraftBackup() {
    }

    static List<Item> write(Draft draft) {
        if (draft.getCategory() == null) {
            return List.of();
        }
        List<Item> items = new ArrayList<>(List.of(
                new Item("category", draft.getCategory().name()),
                new Item("mood", draft.getMood().name()),
                new Item("nickname", draft.getNickname()),
                new Item("post", draft.getPost()),
                new Item("placedInfo", draft.getPlacedInfo())));
        draft.getValues().forEach((id, value) -> items.add(new Item(VALUE + id, value)));
        draft.getKeywords().forEach(word -> items.add(new Item("keyword", word)));
        draft.getCustomKeywords().forEach(word -> items.add(new Item("custom", word)));
        draft.getConfirmed().forEach(id -> items.add(new Item("confirmed", id)));
        return items.stream().filter(item -> !item.value().isEmpty()).toList();
    }

    /** 맡겨 둔 글이 없으면 빈 글입니다. */
    static Draft read(HttpServletRequest request) {
        Draft draft = new Draft();
        Category category = Category.from(request.getParameter("category"));
        if (category == null) {
            return draft;
        }
        draft.setCategory(category);
        draft.setMood(Mood.from(request.getParameter("mood")));
        draft.setNickname(Requests.text(request, "nickname", MemoServlet.MAX_NICKNAME));
        for (FormField field : FormCatalog.fieldsOf(category)) {
            draft.getValues().put(field.id(), Requests.text(request, VALUE + field.id(), MemoServlet.MAX_VALUE));
        }
        draft.setKeywords(texts(request, "keyword", PromptServlet.MAX_KEYWORDS, MAX_KEYWORD));
        draft.getCustomKeywords().addAll(texts(request, "custom", PromptServlet.MAX_CUSTOM, PromptServlet.MAX_WORD));
        draft.getConfirmed().addAll(texts(request, "confirmed", MAX_CONFIRMED, MemoServlet.MAX_VALUE));
        draft.restorePost(Requests.text(request, "post", MAX_POST), Requests.text(request, "placedInfo", MAX_POST));
        return draft;
    }

    private static List<String> texts(HttpServletRequest request, String name, int maxCount, int maxLength) {
        String[] values = request.getParameterValues(name);
        return Stream.ofNullable(values).flatMap(Arrays::stream)
                .filter(value -> !value.isBlank() && value.length() <= maxLength)
                .distinct().limit(maxCount).toList();
    }
}
