package com.blogwriter.web;

import com.blogwriter.form.Category;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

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
        if ("sample".equals(request.getParameter("action"))) {
            Requests.replaceDraft(request, SampleDraft.create());
            Requests.redirect(request, response, "/check");
            return;
        }
        Requests.replaceDraft(request, new Draft());
        Requests.redirect(request, response, "/");
    }
}
