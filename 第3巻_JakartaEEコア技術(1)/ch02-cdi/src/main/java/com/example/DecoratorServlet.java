package com.example;

import jakarta.inject.Inject;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

// /decorator?quantity=10 で、単価 100 円の合計金額を表示する
@WebServlet("/decorator")
public class DecoratorServlet extends HttpServlet {
    @Inject
    private PriceService priceService;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("text/plain;charset=UTF-8");
        int quantity;
        try {
            quantity = Integer.parseInt(req.getParameter("quantity"));
        } catch (NumberFormatException e) {
            resp.setStatus(400);
            resp.getWriter().println("error=invalid quantity");
            return;
        }
        resp.getWriter().println("total=" + priceService.total(100, quantity));
    }
}
