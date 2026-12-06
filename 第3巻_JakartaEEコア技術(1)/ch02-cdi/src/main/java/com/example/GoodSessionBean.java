package com.example;

import jakarta.enterprise.context.SessionScoped;
import java.io.Serializable;

// 良い例: ユーザー固有の状態はセッション単位の Bean に持たせる
@SessionScoped
public class GoodSessionBean implements Serializable {
    private String name;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
