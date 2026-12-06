package com.example;

import jakarta.inject.Inject;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

// /counter?scope=request|session|application でスコープごとのカウンターを 1 つ増やす
@WebServlet("/counter")
public class CounterServlet extends HttpServlet {
    @Inject
    private RequestCounter requestCounter;
    @Inject
    private SessionCounter sessionCounter;
    @Inject
    private ApplicationCounter applicationCounter;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String scope = req.getParameter("scope");
        int count;
        if ("request".equals(scope)) {
            count = requestCounter.increment();
        } else if ("session".equals(scope)) {
            count = sessionCounter.increment();
        } else if ("application".equals(scope)) {
            count = applicationCounter.increment();
        } else {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "invalid scope");
            return;
        }
        resp.setContentType("text/plain;charset=UTF-8");
        resp.getWriter().println("scope=" + scope + " count=" + count);
    }
}
