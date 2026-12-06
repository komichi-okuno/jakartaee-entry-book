package com.example;

import java.util.function.Supplier;
import jakarta.annotation.Resource;
import jakarta.ejb.EJB;
import jakarta.ejb.EJBException;
import jakarta.ejb.Stateless;
import jakarta.transaction.TransactionSynchronizationRegistry;

/** 呼び出し元。メソッドは既定の REQUIRED なので、トランザクション内から TxProbe を呼ぶ。 */
@Stateless
public class TxCaller {
    @EJB
    TxProbe probe;

    @Resource
    TransactionSynchronizationRegistry registry;

    String callerTx() {
        Object key = registry.getTransactionKey();
        return key == null ? "none" : String.valueOf(key);
    }

    // 呼び出し元にトランザクションがある状態で、6 つの属性のメソッドを順に呼ぶ
    public String callAll() {
        String caller = callerTx();
        return String.join("\n",
                "REQUIRED      : " + describe(caller, probe::required),
                "REQUIRES_NEW  : " + describe(caller, probe::requiresNew),
                "SUPPORTS      : " + describe(caller, probe::supports),
                "NOT_SUPPORTED : " + describe(caller, probe::notSupported),
                "MANDATORY     : " + describe(caller, probe::mandatory),
                "NEVER         : " + describe(caller, probe::never));
    }

    // 呼び出し先のトランザクションを、呼び出し元と見比べて言葉にする
    static String describe(String caller, Supplier<String> call) {
        try {
            String callee = call.get();
            if (callee.equals("none")) {
                return "トランザクションなし";
            }
            return callee.equals(caller) ? "呼び出し元と同じトランザクション" : "新しいトランザクション";
        } catch (EJBException e) {
            return "例外 " + e.getClass().getSimpleName();
        }
    }
}
