package com.example;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import jakarta.annotation.Priority;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.context.ConversationScoped;
import jakarta.enterprise.context.RequestScoped;
import jakarta.enterprise.context.SessionScoped;
import jakarta.enterprise.event.Observes;
import jakarta.faces.view.ViewScoped;
import jakarta.interceptor.Interceptor;
import jakarta.interceptor.InterceptorBinding;
import java.io.Serializable;
import java.lang.annotation.Annotation;
import java.lang.reflect.Method;
import org.junit.jupiter.api.Test;

// リフレクションでアノテーションの有無を確かめるテスト。CDI コンテナは起動しない。
// 「スコープ注釈を付け替えたら気付ける」ことだけを担い、スコープ通りに動くか（別セッションで値が分かれる等）は
// CDI コンテナの仕事なので verify/verify-cdi.sh が HTTP で確認する。
class ScopeAnnotationTest {
    private static boolean has(Class<?> type, Class<? extends Annotation> annotation) {
        return type.isAnnotationPresent(annotation);
    }

    @Test
    void counters_haveExpectedScopeAnnotations() {
        assertTrue(has(RequestCounter.class, RequestScoped.class));
        assertTrue(has(SessionCounter.class, SessionScoped.class));
        assertTrue(has(ApplicationCounter.class, ApplicationScoped.class));
        // 取り違えていないこと
        assertFalse(has(RequestCounter.class, SessionScoped.class));
        assertFalse(has(SessionCounter.class, ApplicationScoped.class));
        assertFalse(has(ApplicationCounter.class, RequestScoped.class));
    }

    @Test
    void sessionScopedBeans_areSerializable() {
        // セッションに置く Bean は Serializable にする（SessionScoped / ConversationScoped は passivation capable が必要）
        assertTrue(Serializable.class.isAssignableFrom(SessionCounter.class));
        assertTrue(Serializable.class.isAssignableFrom(GoodSessionBean.class));
        assertTrue(Serializable.class.isAssignableFrom(UserRegConv.class));
    }

    @Test
    void conversationBean_isConversationScoped() {
        assertTrue(has(UserRegConv.class, ConversationScoped.class));
        assertNotNull(UserRegConv.class.getAnnotation(jakarta.inject.Named.class));
    }

    @Test
    void userBean_isViewScoped() {
        assertTrue(has(UserBean.class, ViewScoped.class));
    }

    @Test
    void badAndGoodBeans_haveContrastingScopes() {
        // 悪い例はアプリケーション全体で共有、良い例はセッション単位
        assertTrue(has(BadSharedBean.class, ApplicationScoped.class));
        assertFalse(has(BadSharedBean.class, SessionScoped.class));
        assertTrue(has(GoodSessionBean.class, SessionScoped.class));
        assertFalse(has(GoodSessionBean.class, ApplicationScoped.class));
    }

    @Test
    void interceptor_hasInterceptorBindingAndPriority() {
        assertTrue(has(LoggingInterceptor.class, Interceptor.class));
        assertTrue(has(LoggingInterceptor.class, LogExecution.class));
        Priority priority = LoggingInterceptor.class.getAnnotation(Priority.class);
        assertNotNull(priority, "@Priority が無いとインターセプタは有効化されない");
        assertEquals(Interceptor.Priority.APPLICATION, priority.value());
        assertTrue(has(LogExecution.class, InterceptorBinding.class));
    }

    @Test
    void stockService_reserveHasLogExecutionBinding() throws Exception {
        Method reserve = StockService.class.getMethod("reserve", String.class, int.class);
        assertTrue(reserve.isAnnotationPresent(LogExecution.class));
    }

    @Test
    void listeners_observeOrderCreatedEvent() throws Exception {
        for (Class<?> listener : new Class<?>[] {MailListener.class, PointListener.class}) {
            Method method = listener.getMethod("onOrderCreated", OrderCreatedEvent.class);
            boolean observes = false;
            for (Annotation a : method.getParameterAnnotations()[0]) {
                observes |= a instanceof Observes;
            }
            assertTrue(observes, listener.getSimpleName() + " の引数に @Observes がありません");
        }
    }
}
