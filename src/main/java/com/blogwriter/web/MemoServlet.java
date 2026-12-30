package com.blogwriter.web;

import com.blogwriter.form.Category;
import com.blogwriter.form.FormCatalog;
import com.blogwriter.form.FormField;
import com.blogwriter.form.OpeningHours;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/** 1단계: 메모를 적습니다. */
@WebServlet("/memo")
public class MemoServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final int MAX_NICKNAME = 20;
    private static final int MAX_VALUE = 1_000;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Draft draft = Requests.draft(request);
        Category chosen = Category.from(request.getParameter("category"));
        if (chosen != null) {
            draft.setCategory(chosen);
        }
        if (draft.getCategory() == null) {
            Requests.redirect(request, response, "/");
            return;
        }
        show(request, response, draft);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Draft draft = Requests.draft(request);
        if (draft.getCategory() == null) {
            Requests.redirect(request, response, "/");
            return;
        }
        draft.setNickname(Requests.text(request, "nickname", MAX_NICKNAME));
        for (FormField field : FormCatalog.fieldsOf(draft.getCategory())) {
            String value = Requests.text(request, field.id(), MAX_VALUE);
            draft.getValues().put(field.id(), field.id().equals("hours") ? OpeningHours.tidy(value) : value);
        }
        if (draft.isReady()) {
            Requests.redirect(request, response, "/prompt");
            return;
        }
        List<String> missing = draft.toMemo().missingRequired().stream().map(FormField::id).toList();
        request.setAttribute("missing", missing);
        response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
        show(request, response, draft);
    }

    private void show(HttpServletRequest request, HttpServletResponse response, Draft draft)
            throws ServletException, IOException {
        request.setAttribute("sections", FormCatalog.sectionsOf(draft.getCategory()));
        Requests.show(request, response, "memo");
    }
}
