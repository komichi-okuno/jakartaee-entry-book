package com.example;

import jakarta.inject.Inject;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;

// /interceptor?quantity=3 でインターセプタの記録をレスポンスに出す
@WebServlet("/interceptor")
public class InterceptorServlet extends HttpServlet {
    @Inject
    private StockService stockService;
    @Inject
    private RequestLog requestLog;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("text/plain;charset=UTF-8");
        PrintWriter out = resp.getWriter();
        try {
            int quantity = Integer.parseInt(req.getParameter("quantity"));
            out.println("result=" + stockService.reserve("pen", quantity));
        } catch (IllegalArgumentException e) {
            // NumberFormatException も IllegalArgumentException の一種
            out.println("error=" + e.getMessage());
        }
        requestLog.getLines().forEach(line -> out.println("log: " + line));
    }
}
