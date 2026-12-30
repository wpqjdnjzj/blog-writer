package com.blogwriter.web;

import com.blogwriter.form.Memo;
import com.blogwriter.form.Mood;
import com.blogwriter.writing.InfoBlock;
import com.blogwriter.writing.Keyword;
import com.blogwriter.writing.KeywordSuggester;
import com.blogwriter.writing.PromptBuilder;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** 2단계: 분위기와 단어를 고르고 AI에게 줄 지시문을 만듭니다. */
@WebServlet("/prompt")
public class PromptServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final int MAX_KEYWORDS = 8;
    private static final int MAX_CUSTOM = 10;
    private static final int MAX_WORD = 30;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Draft draft = Requests.draft(request);
        if (!draft.isReady()) {
            Requests.redirect(request, response, "/memo");
            return;
        }
        Memo memo = draft.toMemo();
        List<Keyword> choices = choices(draft, memo);
        // 메모를 고쳐서 더는 추천하지 않는 단어는 선택에서도 뺍니다.
        List<String> words = choices.stream().map(Keyword::word).toList();
        draft.setKeywords(draft.getKeywords().stream().filter(words::contains).toList());

        request.setAttribute("moods", Mood.values());
        request.setAttribute("choices", choices);
        request.setAttribute("maxKeywords", MAX_KEYWORDS);
        request.setAttribute("hasInfo", !InfoBlock.of(memo).isEmpty());
        request.setAttribute("prompt",
                new PromptBuilder().writing(memo, draft.getMood(), draft.getNickname(), draft.getKeywords()));
        Requests.show(request, response, "prompt");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Draft draft = Requests.draft(request);
        draft.setMood(Mood.from(request.getParameter("mood")));

        String[] chosen = request.getParameterValues("keyword");
        List<String> keywords = new ArrayList<>(chosen == null ? List.of() : Arrays.asList(chosen));
        String custom = Requests.text(request, "custom", MAX_WORD);
        if (!custom.isEmpty() && draft.getCustomKeywords().size() < MAX_CUSTOM) {
            if (!draft.getCustomKeywords().contains(custom)) {
                draft.getCustomKeywords().add(custom);
            }
            keywords.add(custom);
        }
        draft.setKeywords(keywords.stream().distinct().limit(MAX_KEYWORDS).toList());
        Requests.redirect(request, response, "/prompt");
    }

    private List<Keyword> choices(Draft draft, Memo memo) {
        List<Keyword> choices = new ArrayList<>(new KeywordSuggester().suggest(memo));
        for (String custom : draft.getCustomKeywords()) {
            if (choices.stream().noneMatch(keyword -> keyword.word().equals(custom))) {
                choices.add(new Keyword(custom, "직접 추가"));
            }
        }
        return choices;
    }
}
