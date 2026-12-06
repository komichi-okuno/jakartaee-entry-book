package com.example;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import jakarta.interceptor.InvocationContext;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.List;
import org.junit.jupiter.api.Test;

// インターセプタは InvocationContext の代役で、前後の記録・例外時の挙動だけを確かめる。
// 実際にインターセプタが呼ばれるか（@Priority による有効化など）は CDI の仕事で、verify/verify-cdi.sh が確認する。
class InterceptorEventTest {
    // InvocationContext の最小の代役。getMethod と proceed だけ動く
    private static InvocationContext context(java.util.concurrent.Callable<Object> body)
            throws NoSuchMethodException {
        Method method = StockService.class.getMethod("reserve", String.class, int.class);
        InvocationHandler handler = (proxy, m, args) -> switch (m.getName()) {
            case "getMethod" -> method;
            case "proceed" -> body.call();
            default -> throw new UnsupportedOperationException(m.getName());
        };
        return (InvocationContext) Proxy.newProxyInstance(
                InvocationContext.class.getClassLoader(), new Class<?>[] {InvocationContext.class}, handler);
    }

    @Test
    void interceptor_recordsBeforeAndAfter() throws Exception {
        LoggingInterceptor interceptor = new LoggingInterceptor();
        RequestLog log = new RequestLog();
        TestSupport.inject(interceptor, "requestLog", log);
        Object result = interceptor.log(context(() -> "ok"));
        assertEquals("ok", result);
        assertEquals(List.of("before reserve", "after reserve"), log.getLines());
    }

    @Test
    void interceptor_exceptionIsRecordedAndRethrown() throws Exception {
        LoggingInterceptor interceptor = new LoggingInterceptor();
        RequestLog log = new RequestLog();
        TestSupport.inject(interceptor, "requestLog", log);
        assertThrows(IllegalStateException.class, () -> interceptor.log(context(() -> {
            throw new IllegalStateException("boom");
        })));
        assertEquals(List.of("before reserve", "failed reserve IllegalStateException", "after reserve"),
                log.getLines());
    }

    @Test
    void stockService_invalidQuantityThrowsException() {
        StockService service = new StockService();
        assertEquals("pen x 3", service.reserve("pen", 3));
        assertThrows(IllegalArgumentException.class, () -> service.reserve("pen", 0));
    }

    // リスナーのメソッドを直接呼ぶだけ。fire から @Observes への到達は CDI の仕事なので、
    // ここでは確かめない（verify/verify-cdi.sh の /event が確認する。@Observes の有無は ScopeAnnotationTest）。
    @Test
    void listeners_recordToRequestLog_whenCalledDirectly() throws Exception {
        RequestLog log = new RequestLog();
        MailListener mail = new MailListener();
        PointListener point = new PointListener();
        TestSupport.inject(mail, "requestLog", log);
        TestSupport.inject(point, "requestLog", log);
        OrderCreatedEvent event = new OrderCreatedEvent("book");
        mail.onOrderCreated(event);
        point.onOrderCreated(event);
        assertEquals(List.of("mail sent: book", "point added: book"), log.getLines());
    }
}
