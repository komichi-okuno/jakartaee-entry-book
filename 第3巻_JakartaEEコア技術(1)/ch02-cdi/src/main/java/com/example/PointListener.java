package com.example;

import jakarta.annotation.Priority;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;

public class PointListener {
    @Inject
    private RequestLog requestLog;

    public void onOrderCreated(@Observes @Priority(2) OrderCreatedEvent event) {
        requestLog.add("point added: " + event.item());
    }
}
