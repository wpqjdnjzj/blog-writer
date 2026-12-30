package com.blogwriter.web;

import com.blogwriter.form.Category;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Objects;

/** 첫 화면입니다. POST로 예시를 불러오거나 처음부터 새로 시작합니다. */
@WebServlet("")
public class HomeServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setAttribute("categories", Category.values());
        Requests.draft(request);
        Requests.show(request, response, "home");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        switch (Objects.requireNonNullElse(request.getParameter("action"), "")) {
            case "sample" -> {
                Requests.replaceDraft(request, SampleDraft.create());
                Requests.redirect(request, response, "/check");
            }
            case "resume" -> {
                // 서버가 꺼졌다 켜져서 비어 있을 때만 브라우저에 맡겨 둔 글로 채웁니다.
                if (Requests.draft(request).getCategory() == null) {
                    Requests.replaceDraft(request, DraftBackup.read(request));
                }
                response.setStatus(HttpServletResponse.SC_NO_CONTENT);
            }
            default -> {
                Requests.replaceDraft(request, new Draft());
                Requests.redirect(request, response, "/");
            }
        }
    }
}
