package com.example;

import jakarta.inject.Inject;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;

// /event?item=book で注文イベントを発火し、受信側の記録をレスポンスに出す
@WebServlet("/event")
public class EventServlet extends HttpServlet {
    @Inject
    private OrderService orderService;
    @Inject
    private RequestLog requestLog;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("text/plain;charset=UTF-8");
        orderService.create(req.getParameter("item"));
        PrintWriter out = resp.getWriter();
        out.println("fired");
        requestLog.getLines().forEach(line -> out.println("log: " + line));
    }
}
