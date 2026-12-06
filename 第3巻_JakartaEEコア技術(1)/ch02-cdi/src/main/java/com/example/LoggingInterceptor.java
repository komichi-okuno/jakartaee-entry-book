package com.example;

import jakarta.annotation.Priority;
import jakarta.inject.Inject;
import jakarta.interceptor.AroundInvoke;
import jakarta.interceptor.Interceptor;
import jakarta.interceptor.InvocationContext;

@Interceptor
@LogExecution
@Priority(Interceptor.Priority.APPLICATION)
public class LoggingInterceptor {
    @Inject
    private RequestLog requestLog;

    // メソッドの前後で実行したい共通処理を記述する
    @AroundInvoke
    public Object log(InvocationContext context) throws Exception {
        String name = context.getMethod().getName();
        requestLog.add("before " + name);
        try {
            return context.proceed();
        } catch (Exception e) {
            requestLog.add("failed " + name + " " + e.getClass().getSimpleName());
            throw e;
        } finally {
            requestLog.add("after " + name);
        }
    }
}
