package com.example;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import jakarta.transaction.TransactionSynchronizationRegistry;
import java.lang.reflect.Proxy;
import java.util.List;
import org.junit.jupiter.api.Test;

/** コンテナなしで、Bean の中のロジックだけを確かめる。 */
class BeanLogicTest {
    private static TransactionSynchronizationRegistry registryReturning(Object key) {
        return (TransactionSynchronizationRegistry) Proxy.newProxyInstance(
            BeanLogicTest.class.getClassLoader(), new Class<?>[] {TransactionSynchronizationRegistry.class},
            (proxy, method, args) -> "getTransactionKey".equals(method.getName()) ? key : null);
    }

    @Test
    void cartKeepsItemsInOrder() {
        CartBean cart = new CartBean();
        cart.add("pen");
        cart.add("book");
        assertEquals(List.of("pen", "book"), cart.getItems());
    }

    @Test
    void cartInvalidItemThrowsException() {
        CartBean cart = new CartBean();
        assertThrows(InvalidItemException.class, () -> cart.add(" "));
        assertThrows(InvalidItemException.class, () -> cart.add(null));
        assertEquals(List.of(), cart.getItems());
    }

    @Test
    void cartsAreIndependentInstances() {
        CartBean a = new CartBean();
        CartBean b = new CartBean();
        a.add("pen");
        assertEquals(List.of(), b.getItems());
    }

    @Test
    void counterIncrementAndInit() {
        SharedCounter c = new SharedCounter();
        c.init();
        c.increment();
        c.increment();
        assertEquals(1, c.getInitCount());
        assertEquals(2, c.getCount());
    }

    @Test
    void txProbeReturnsKeyInTransaction() {
        TxProbe p = new TxProbe();
        p.registry = registryReturning("tx-1");
        assertEquals("tx-1", p.required());
    }

    @Test
    void txProbeReturnsNoneWithoutTransaction() {
        TxProbe p = new TxProbe();
        p.registry = registryReturning(null);
        assertEquals("none", p.never());
    }
}
