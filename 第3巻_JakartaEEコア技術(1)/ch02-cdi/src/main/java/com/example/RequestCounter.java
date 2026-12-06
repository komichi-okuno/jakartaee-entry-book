package com.example;

import jakarta.enterprise.context.RequestScoped;

@RequestScoped
public class RequestCounter {
    private int count;

    public int increment() {
        return ++count;
    }
}
