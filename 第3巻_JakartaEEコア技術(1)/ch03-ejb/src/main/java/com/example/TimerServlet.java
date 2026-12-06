package com.example;

import jakarta.ejb.EJB;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/** 9.4: ShortTimer の実行回数と、登録されているカレンダータイマの一覧。 */
@WebServlet("/timer")
public class TimerServlet extends HttpServlet {
    @EJB
    ShortTimer shortTimer;

    @EJB
    BatchJob batchJob; // 原稿の @Schedule(hour="2", ...) を持つ Bean

    @EJB
    RestartCheckTimer restartCheckTimer;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("text/plain;charset=UTF-8");
        if (req.getParameter("register") != null) {
            restartCheckTimer.register();
            resp.getWriter().println("registered");
            return;
        }
        resp.getWriter().println("memoryCount=" + shortTimer.getMemoryCount());
        resp.getWriter().println("persistentCount=" + shortTimer.getPersistentCount());
        for (String t : shortTimer.describeTimers()) {
            resp.getWriter().println("timer=" + t);
        }
    }
}
