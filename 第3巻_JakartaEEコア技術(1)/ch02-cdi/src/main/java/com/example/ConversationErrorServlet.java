package com.example;

import jakarta.inject.Inject;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

// 会話を開始せずに end() を呼ぶと例外になることを確認する（異常系の確認用）
@WebServlet("/conversation-error")
public class ConversationErrorServlet extends HttpServlet {
    @Inject
    private UserRegConv userRegConv;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("text/plain;charset=UTF-8");
        try {
            userRegConv.endWithoutCheck();
            resp.getWriter().println("no exception");
        } catch (IllegalStateException e) {
            resp.setStatus(HttpServletResponse.SC_CONFLICT);
            resp.getWriter().println("exception=IllegalStateException");
        }
    }
}
