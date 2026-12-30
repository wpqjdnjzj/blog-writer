package com.blogwriter.web;

import com.blogwriter.check.FactChecker;
import com.blogwriter.writing.Ending;
import com.blogwriter.writing.Post;
import com.blogwriter.writing.StyledPost;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/** 5단계: 확인한 글에 디자인을 입혀 보여 주고 서식까지 복사하게 합니다. */
@WebServlet("/design")
public class DesignServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Draft draft = Requests.draft(request);
        if (!draft.hasPost()) {
            Requests.redirect(request, response, "/check");
            return;
        }
        draft.updateInfo();
        Post post = Post.parse(draft.getPost());
        request.setAttribute("openFindings", new FactChecker()
                .check(draft.getPlainPost(), draft.toMemo(), draft.getKeywords())
                .without(draft.getConfirmed()).findings().size());
        request.setAttribute("hasEnding", Ending.isIn(draft.getPost()));
        request.setAttribute("parsed", post);
        request.setAttribute("styled", StyledPost.of(post.body()));
        Requests.show(request, response, "design");
    }
}
