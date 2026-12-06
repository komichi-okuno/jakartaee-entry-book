package com.example;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import jakarta.enterprise.context.Conversation;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

// Conversation の代役（Proxy）で UserRegConv のロジック（begin の二重開始ガード、end の呼び出し）だけを確かめる。
// 会話スコープそのものの動き（cid の引き継ぎ等）は CDI コンテナの仕事で、verify/verify-cdi.sh が確認する。
class UserRegConvTest {
    // Conversation の最小の代役。呼ばれたメソッド名を記録し、transient の状態を持つ
    private static class Fake {
        boolean isTransient = true;
        final List<String> calls = new ArrayList<>();

        Conversation proxy() {
            return (Conversation) Proxy.newProxyInstance(Conversation.class.getClassLoader(),
                    new Class<?>[] {Conversation.class}, (p, m, args) -> {
                        switch (m.getName()) {
                            case "isTransient" -> {
                                return isTransient;
                            }
                            case "begin" -> {
                                calls.add("begin");
                                isTransient = false;
                            }
                            case "end" -> {
                                if (isTransient) {
                                    throw new IllegalStateException("transient conversation");
                                }
                                calls.add("end");
                                isTransient = true;
                            }
                            default -> throw new UnsupportedOperationException(m.getName());
                        }
                        return null;
                    });
        }
    }

    private static UserRegConv newConv(Fake fake) throws ReflectiveOperationException {
        UserRegConv conv = new UserRegConv();
        TestSupport.inject(conv, "conversation", fake.proxy());
        return conv;
    }

    @Test
    void begin_startsOnlyOnce() throws Exception {
        Fake fake = new Fake();
        UserRegConv conv = newConv(fake);
        conv.begin();
        conv.begin();
        assertEquals(List.of("begin"), fake.calls);
    }

    @Test
    void complete_endsConversationAndReturnsRedirect() throws Exception {
        Fake fake = new Fake();
        UserRegConv conv = newConv(fake);
        conv.begin();
        assertEquals("complete.xhtml?faces-redirect=true", conv.complete());
        assertEquals(List.of("begin", "end"), fake.calls);
    }

    // 検証対象は UserRegConv の振る舞い: begin() していない（transient の）ときでも complete() は
    // end() を呼び、end() が投げた例外を握りつぶさず、完了画面への遷移も返さないこと。
    // 例外を投げるのは Fake なので、本物の Weld が同じ状況で例外になること自体は
    // verify/verify-cdi.sh の /conversation-error（HTTP 409）が確認する。
    @Test
    void complete_invalidWhenTransient_callsEndAndPropagatesException() throws Exception {
        Fake fake = new Fake();
        UserRegConv conv = newConv(fake);
        assertThrows(IllegalStateException.class, conv::complete);
        assertTrue(fake.isTransient);
        assertEquals(List.of(), fake.calls); // end が受理されたら "end" が記録される。記録なし = 完了していない
    }

    @Test
    void endWithoutCheck_invalidWhenTransient_propagatesException() throws Exception {
        UserRegConv conv = newConv(new Fake());
        assertThrows(IllegalStateException.class, conv::endWithoutCheck);
    }

    @Test
    void endWithoutCheck_afterBegin_endsConversation() throws Exception {
        Fake fake = new Fake();
        UserRegConv conv = newConv(fake);
        conv.begin();
        conv.endWithoutCheck();
        assertEquals(List.of("begin", "end"), fake.calls);
    }
}
