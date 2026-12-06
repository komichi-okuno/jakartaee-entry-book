package com.example;

import jakarta.ejb.Stateless;
import jakarta.ejb.TransactionAttribute;
import jakarta.ejb.TransactionAttributeType;

@Stateless
public class AuditService {
    @TransactionAttribute(TransactionAttributeType.REQUIRES_NEW)
    public void writeAuditLog() {
        // 監査ログの書き込みなど
    }
}
