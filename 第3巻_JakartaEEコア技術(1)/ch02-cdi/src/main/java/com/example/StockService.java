package com.example;

import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class StockService {
    @LogExecution
    public String reserve(String item, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("invalid quantity: " + quantity);
        }
        return item + " x " + quantity;
    }
}
