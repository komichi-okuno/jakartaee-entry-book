package com.example;

import jakarta.enterprise.context.RequestScoped;
import java.util.ArrayList;
import java.util.List;

// インターセプタとイベントの動きを、レスポンスに出すためにリクエスト単位で記録する
@RequestScoped
public class RequestLog {
    private final List<String> lines = new ArrayList<>();

    public void add(String line) {
        lines.add(line);
    }

    public List<String> getLines() {
        return lines;
    }
}
