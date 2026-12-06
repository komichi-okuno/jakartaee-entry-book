package com.example;

import jakarta.enterprise.context.ApplicationScoped;

// 悪い例（8.5.5）: アプリケーション全体で共有される Bean にユーザー固有の状態を持たせている
@ApplicationScoped
public class BadSharedBean {
    private String name;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
