package com.example;

import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class UserService {
    public String greet(String name) {
        return "Hello, " + name;
    }
}
