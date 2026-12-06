package com.example;

import jakarta.inject.Inject;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

// /scope-mix?name=Alice で名前を保存して返す。name を省略すると保存済みの値だけを返す。
@WebServlet("/scope-mix")
public class ScopeMixServlet extends HttpServlet {
    @Inject
    private BadSharedBean bad;
    @Inject
    private GoodSessionBean good;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String name = req.getParameter("name");
        if (name != null) {
            bad.setName(name);
            good.setName(name);
        }
        resp.setContentType("text/plain;charset=UTF-8");
        resp.getWriter().println("bad=" + bad.getName());
        resp.getWriter().println("good=" + good.getName());
    }
}
