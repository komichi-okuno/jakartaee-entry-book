package com.example;

import jakarta.annotation.Priority;
import jakarta.decorator.Decorator;
import jakarta.decorator.Delegate;
import jakarta.enterprise.inject.Any;
import jakarta.inject.Inject;
import jakarta.interceptor.Interceptor;

// 元の処理を書き換えずに「10 個以上なら 1 割引き」を足す
@Decorator
@Priority(Interceptor.Priority.APPLICATION)
public class BulkDiscountDecorator implements PriceService {
    @Inject
    @Delegate
    @Any
    PriceService delegate;

    @Override
    public int total(int unitPrice, int quantity) {
        int total = delegate.total(unitPrice, quantity);
        if (quantity >= 10) {
            return total * 9 / 10;
        }
        return total;
    }
}
