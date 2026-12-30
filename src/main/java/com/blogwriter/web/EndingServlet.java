package com.blogwriter.web;

import com.blogwriter.check.CheckResult;
import com.blogwriter.check.FactChecker;
import com.blogwriter.writing.Ending;
import com.blogwriter.writing.PromptBuilder;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/** 4단계: 확인한 본문을 토대로 꿀팁, FAQ, 3줄 결론을 쓰고 글 끝에 붙입니다. */
@WebServlet("/ending")
public class EndingServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final int MAX_ENDING = 5_000;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Draft draft = Requests.draft(request);
        if (!draft.hasPost()) {
            Requests.redirect(request, response, "/check");
            return;
        }
        show(request, response, draft);
    }

    private void show(HttpServletRequest request, HttpServletResponse response, Draft draft)
            throws ServletException, IOException {
        String body = Ending.bodyOf(draft.getPlainPost());
        CheckResult result = new FactChecker().check(body, draft.toMemo(), draft.getKeywords());
        request.setAttribute("openFindings", result.without(draft.getConfirmed()).findings().size());
        request.setAttribute("prompt", new PromptBuilder().ending(body, draft.getMood(), draft.getKeywords()));
        request.setAttribute("attached", Ending.isIn(draft.getPost()));
        request.setAttribute("maxEnding", MAX_ENDING);
        Requests.show(request, response, "ending");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Draft draft = Requests.draft(request);
        String ending = Requests.text(request, "ending", MAX_ENDING);
        if (!draft.hasPost() || ending.isEmpty()) {
            Requests.redirect(request, response, "/ending");
            return;
        }
        if (PromptBuilder.isPrompt(ending)) {
            request.setAttribute("pastedPrompt", true);
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            show(request, response, draft);
            return;
        }
        draft.setPost(Ending.attach(draft.getPost(), ending));
        Requests.redirect(request, response, "/check");
    }
}
