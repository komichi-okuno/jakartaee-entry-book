package com.example;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Event;
import jakarta.inject.Inject;

@ApplicationScoped
public class OrderService {
    @Inject
    private Event<OrderCreatedEvent> event;

    public void create(String item) {
        // 注文登録の処理（省略）
        event.fire(new OrderCreatedEvent(item));
    }
}
