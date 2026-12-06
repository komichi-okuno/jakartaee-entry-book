package com.example;

import jakarta.enterprise.context.ApplicationScoped;

// 元の処理: 単価 × 数量を返すだけ
@ApplicationScoped
public class BasicPriceService implements PriceService {
    @Override
    public int total(int unitPrice, int quantity) {
        return unitPrice * quantity;
    }
}
