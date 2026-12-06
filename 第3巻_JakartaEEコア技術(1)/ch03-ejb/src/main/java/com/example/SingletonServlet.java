package com.example;

import jakarta.ejb.EJB;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/** 9.2.3: SharedCounter（Singleton）の初期化回数と、@Lock(WRITE) による加算。?inc=1 で加算。 */
@WebServlet("/singleton")
public class SingletonServlet extends HttpServlet {
    @EJB
    SharedCounter counter;

    @EJB
    CacheInitializer cacheInitializer; // 原稿の @Singleton @Startup（参照できること）

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("text/plain;charset=UTF-8");
        if (req.getParameter("inc") != null) {
            counter.increment();
        }
        resp.getWriter().println("initCount=" + counter.getInitCount());
        resp.getWriter().println("count=" + counter.getCount());
    }
}
