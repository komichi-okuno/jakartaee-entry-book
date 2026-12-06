package com.example;

import jakarta.annotation.Resource;
import jakarta.ejb.Stateless;
import jakarta.ejb.TransactionAttribute;
import jakarta.ejb.TransactionAttributeType;
import jakarta.transaction.TransactionSynchronizationRegistry;

/** 9.3 の動作確認用。呼ばれた時点のトランザクション識別子を返す（DB は使わない）。 */
@Stateless
public class TxProbe {
    @Resource
    TransactionSynchronizationRegistry registry;

    String currentTx() {
        Object key = registry.getTransactionKey();
        return key == null ? "none" : String.valueOf(key);
    }

    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public String required() {
        return currentTx();
    }

    @TransactionAttribute(TransactionAttributeType.REQUIRES_NEW)
    public String requiresNew() {
        return currentTx();
    }

    @TransactionAttribute(TransactionAttributeType.SUPPORTS)
    public String supports() {
        return currentTx();
    }

    @TransactionAttribute(TransactionAttributeType.NOT_SUPPORTED)
    public String notSupported() {
        return currentTx();
    }

    @TransactionAttribute(TransactionAttributeType.MANDATORY)
    public String mandatory() {
        return currentTx();
    }

    @TransactionAttribute(TransactionAttributeType.NEVER)
    public String never() {
        return currentTx();
    }
}
