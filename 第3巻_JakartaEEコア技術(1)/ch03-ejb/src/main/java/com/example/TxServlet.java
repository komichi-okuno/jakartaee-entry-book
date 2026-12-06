package com.example;

import jakarta.ejb.EJB;
import jakarta.ejb.EJBException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;

/**
 * 9.3: トランザクション属性の確認。?case=... で場面を選ぶ。
 * サーブレットはトランザクションを開始しないため、直接 TxProbe を呼ぶと「トランザクションなし」の呼び出しになる。
 */
@WebServlet("/tx")
public class TxServlet extends HttpServlet {
    @EJB
    TxProbe probe;

    @EJB
    TxCaller caller;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("text/plain;charset=UTF-8");
        PrintWriter out = resp.getWriter();
        String c = String.valueOf(req.getParameter("case"));
        switch (c) {
            // サーブレットはトランザクションを開始しないので、ここから直接呼ぶと「トランザクションなし」
            case "no-tx" -> {
                out.println("REQUIRED      : " + TxCaller.describe("none", probe::required));
                out.println("REQUIRES_NEW  : " + TxCaller.describe("none", probe::requiresNew));
                out.println("SUPPORTS      : " + TxCaller.describe("none", probe::supports));
                out.println("NOT_SUPPORTED : " + TxCaller.describe("none", probe::notSupported));
                out.println("MANDATORY     : " + TxCaller.describe("none", probe::mandatory));
                out.println("NEVER         : " + TxCaller.describe("none", probe::never));
            }
            // TxCaller（REQUIRED）を経由すると「トランザクションあり」
            case "in-tx" -> out.println(caller.callAll());
            default -> {
                resp.setStatus(400);
                out.println("error=invalid case: " + c);
            }
        }
    }
}
