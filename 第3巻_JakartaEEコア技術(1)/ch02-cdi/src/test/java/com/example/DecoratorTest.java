package com.example;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class DecoratorTest {
    private PriceService decorated() {
        BulkDiscountDecorator decorator = new BulkDiscountDecorator();
        decorator.delegate = new BasicPriceService();
        return decorator;
    }

    @Test
    void noDiscountUnderTen() {
        assertEquals(900, decorated().total(100, 9));
    }

    @Test
    void discountFromTen() {
        assertEquals(900, decorated().total(100, 10));
        assertEquals(1800, decorated().total(100, 20));
    }
}
