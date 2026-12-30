package com.blogwriter.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/** 서블릿들이 함께 쓰는 요청 처리입니다. */
final class Requests {

    private static final String DRAFT = "draft";

    private Requests() {
    }

    static Draft draft(HttpServletRequest request) {
        Draft draft = (Draft) request.getSession().getAttribute(DRAFT);
        return draft == null ? replaceDraft(request, new Draft()) : draft;
    }

    static Draft replaceDraft(HttpServletRequest request, Draft draft) {
        request.getSession().setAttribute(DRAFT, draft);
        return draft;
    }

    /** 앞뒤 공백을 지우고 줄바꿈을 \n으로 맞춘 값입니다. 없으면 빈 문자열이고, maxLength보다 길면 자릅니다. */
    static String text(HttpServletRequest request, String name, int maxLength) {
        String value = request.getParameter(name);
        if (value == null) {
            return "";
        }
        value = value.replace("\r\n", "\n").strip();
        return value.length() > maxLength ? value.substring(0, maxLength) : value;
    }

    static void show(HttpServletRequest request, HttpServletResponse response, String view)
            throws ServletException, IOException {
        request.getRequestDispatcher("/WEB-INF/views/" + view + ".jsp").forward(request, response);
    }

    static void redirect(HttpServletRequest request, HttpServletResponse response, String path) throws IOException {
        response.sendRedirect(request.getContextPath() + path);
    }
}
