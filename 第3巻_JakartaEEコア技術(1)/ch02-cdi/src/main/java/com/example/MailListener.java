package com.example;

import jakarta.annotation.Priority;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;

public class MailListener {
    @Inject
    private RequestLog requestLog;

    public void onOrderCreated(@Observes @Priority(1) OrderCreatedEvent event) {
        requestLog.add("mail sent: " + event.item());
    }
}
