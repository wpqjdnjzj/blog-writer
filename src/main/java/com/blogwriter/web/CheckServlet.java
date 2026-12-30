package com.blogwriter.web;

import com.blogwriter.check.CheckResult;
import com.blogwriter.check.FactChecker;
import com.blogwriter.check.Finding;
import com.blogwriter.form.Memo;
import com.blogwriter.writing.Ending;
import com.blogwriter.writing.Post;
import com.blogwriter.writing.PromptBuilder;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/** 3단계: AI가 써 준 글을 붙여넣고 메모와 비교합니다. */
@WebServlet("/check")
public class CheckServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final int MAX_POST = 20_000;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Draft draft = Requests.draft(request);
        if (!draft.isReady()) {
            Requests.redirect(request, response, "/memo");
            return;
        }
        show(request, response, draft);
    }

    private void show(HttpServletRequest request, HttpServletResponse response, Draft draft)
            throws ServletException, IOException {
        draft.updateInfo();
        if (!draft.getPost().isEmpty()) {
            Memo memo = draft.toMemo();
            CheckResult result = new FactChecker().check(draft.getPlainPost(), memo, draft.getKeywords());
            // 글을 고쳐서 사라진 항목은 확인 기록에서도 지웁니다. 나중에 다시 나타나면 새로 확인합니다.
            List<String> found = result.findings().stream().map(Finding::id).toList();
            draft.getConfirmed().retainAll(found);

            request.setAttribute("result", result.without(draft.getConfirmed()));
            request.setAttribute("parsed", Post.parse(draft.getPlainPost()));
            request.setAttribute("hasEnding", Ending.isIn(draft.getPost()));
            request.setAttribute("recheck", new PromptBuilder().recheck(memo, draft.getPlainPost()));
        }
        request.setAttribute("maxPost", MAX_POST);
        Requests.show(request, response, "check");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Draft draft = Requests.draft(request);
        if (!draft.isReady()) {
            Requests.redirect(request, response, "/memo");
            return;
        }
        String post = Requests.text(request, "post", MAX_POST);
        if (PromptBuilder.isPrompt(post)) {
            request.setAttribute("pastedPrompt", true);
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            show(request, response, draft);
            return;
        }
        draft.setPost(post);
        String confirm = request.getParameter("confirm");
        if (confirm != null) {
            draft.getConfirmed().add(confirm);
        }
        Requests.redirect(request, response, "/check");
    }
}
