package com.example;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import jakarta.ejb.Lock;
import jakarta.ejb.LockType;
import jakarta.ejb.Schedule;
import jakarta.ejb.Singleton;
import jakarta.ejb.Startup;
import jakarta.ejb.Stateful;
import jakarta.ejb.Stateless;
import jakarta.ejb.TransactionAttribute;
import jakarta.ejb.TransactionAttributeType;
import org.junit.jupiter.api.Test;

/** 注釈が付いていることをリフレクションで確かめる（コンテナの動作は確かめない）。 */
class EjbAnnotationTest {
    @Test
    void sessionBeanTypes() {
        assertNotNull(PaymentService.class.getAnnotation(Stateless.class));
        assertNotNull(CartBean.class.getAnnotation(Stateful.class));
        assertNotNull(CacheInitializer.class.getAnnotation(Singleton.class));
        assertNotNull(CacheInitializer.class.getAnnotation(Startup.class));
        assertNotNull(SharedCounter.class.getAnnotation(Singleton.class));
    }

    @Test
    void auditLogRequiresNew() throws Exception {
        TransactionAttribute ta = AuditService.class.getMethod("writeAuditLog")
            .getAnnotation(TransactionAttribute.class);
        assertEquals(TransactionAttributeType.REQUIRES_NEW, ta.value());
    }

    @Test
    void txProbeAttributes() throws Exception {
        assertEquals(TransactionAttributeType.REQUIRED, attr("required"));
        assertEquals(TransactionAttributeType.REQUIRES_NEW, attr("requiresNew"));
        assertEquals(TransactionAttributeType.MANDATORY, attr("mandatory"));
        assertEquals(TransactionAttributeType.SUPPORTS, attr("supports"));
        assertEquals(TransactionAttributeType.NOT_SUPPORTED, attr("notSupported"));
        assertEquals(TransactionAttributeType.NEVER, attr("never"));
    }

    private TransactionAttributeType attr(String method) throws Exception {
        return TxProbe.class.getMethod(method).getAnnotation(TransactionAttribute.class).value();
    }

    @Test
    void batchScheduleIsPersistentAt0200() throws Exception {
        Schedule s = BatchJob.class.getMethod("executeBatch").getAnnotation(Schedule.class);
        assertEquals("2", s.hour());
        assertEquals("0", s.minute());
        assertTrue(s.persistent());
    }

    @Test
    void sharedCounterLocks() throws Exception {
        assertEquals(LockType.WRITE, SharedCounter.class.getMethod("increment").getAnnotation(Lock.class).value());
        assertEquals(LockType.READ, SharedCounter.class.getMethod("getCount").getAnnotation(Lock.class).value());
    }

    @Test
    void shortTimersAreSeparateFromManuscriptBatch() throws Exception {
        assertEquals("*/5", ShortTimer.class.getMethod("tickMemory").getAnnotation(Schedule.class).second());
        assertTrue(ShortTimer.class.getMethod("tickPersistent").getAnnotation(Schedule.class).persistent());
    }
}
