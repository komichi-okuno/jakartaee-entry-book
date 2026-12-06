package com.example;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

// カウンターの「数え方」だけを確かめるテスト。スコープごとの寿命の違いは CDI コンテナの機能なので、
// ここでは確かめない（アノテーションは ScopeAnnotationTest、実際の寿命は verify/verify-cdi.sh が確認する）。
class CounterTest {
    @Test
    void requestCounter_incrementCountsUpFromOne() {
        RequestCounter counter = new RequestCounter();
        assertEquals(1, counter.increment());
        assertEquals(2, counter.increment());
    }

    @Test
    void sessionCounter_incrementCountsUpFromOne() {
        SessionCounter counter = new SessionCounter();
        assertEquals(1, counter.increment());
        assertEquals(2, counter.increment());
    }

    @Test
    void applicationCounter_incrementCountsUpFromOne() {
        ApplicationCounter counter = new ApplicationCounter();
        assertEquals(1, counter.increment());
        assertEquals(2, counter.increment());
    }

    @Test
    void userService_greet() {
        assertEquals("Hello, CDI", new UserService().greet("CDI"));
    }
}
