package com.example;

import jakarta.enterprise.context.SessionScoped;
import java.io.Serializable;

@SessionScoped
public class SessionCounter implements Serializable {
    private int count;

    public int increment() {
        return ++count;
    }
}
