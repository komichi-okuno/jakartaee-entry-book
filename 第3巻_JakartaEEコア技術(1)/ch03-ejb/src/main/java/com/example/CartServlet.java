package com.example;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import javax.naming.InitialContext;
import javax.naming.NamingException;

/** 9.2.2: HTTP セッションごとに Stateful の CartBean を 1 つ持つ。?add=商品名 で追加、なしで参照。 */
@WebServlet("/cart")
public class CartServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("text/plain;charset=UTF-8");
        HttpSession session = req.getSession();
        CartBean cart = (CartBean) session.getAttribute("cart");
        if (cart == null) {
            try {
                // Stateful は呼び出しごとに新しいインスタンスが必要なので、@EJB 注入ではなく lookup する
                cart = (CartBean) new InitialContext().lookup("java:module/CartBean");
            } catch (NamingException e) {
                throw new IOException(e);
            }
            session.setAttribute("cart", cart);
        }
        String add = req.getParameter("add");
        if (add != null) {
            try {
                cart.add(add);
            } catch (InvalidItemException e) {
                resp.setStatus(400);
                resp.getWriter().println("error=" + e.getMessage());
                return;
            }
        }
        resp.getWriter().println("items=" + String.join(",", cart.getItems()));
    }
}
