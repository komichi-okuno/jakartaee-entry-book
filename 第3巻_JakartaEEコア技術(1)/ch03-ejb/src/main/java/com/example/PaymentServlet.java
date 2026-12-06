package com.example;

import jakarta.ejb.EJB;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/** 9.2.1: Stateless の PaymentService を呼ぶ。 */
@WebServlet("/payment")
public class PaymentServlet extends HttpServlet {
    @EJB
    PaymentService paymentService;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("text/plain;charset=UTF-8");
        paymentService.execute();
        resp.getWriter().println("executed");
    }
}
