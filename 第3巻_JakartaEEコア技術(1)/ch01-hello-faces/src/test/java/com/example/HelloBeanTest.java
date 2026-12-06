package com.example;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import org.junit.jupiter.api.Test;

class HelloBeanTest {

    @Test
    void defaultNameIsHello() {
        assertEquals("Hello", new HelloBean().getName());
    }

    @Test
    void setterChangesName() {
        HelloBean bean = new HelloBean();
        bean.setName("こんにちは");
        assertEquals("こんにちは", bean.getName());
    }

    @Test
    void showPrintsNameToStandardOutput() {
        PrintStream original = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        System.setOut(new PrintStream(buffer, true, java.nio.charset.StandardCharsets.UTF_8));
        try {
            HelloBean bean = new HelloBean();
            bean.setName("こんにちは");
            bean.show();
        } finally {
            System.setOut(original);
        }
        assertEquals("こんにちは" + System.lineSeparator(),
                buffer.toString(java.nio.charset.StandardCharsets.UTF_8));
    }

    @Test
    void showWithInvalidNullNamePrintsNull() {
        // 異常系: name が null でも例外にならず "null" と出力される（show は入力チェックをしない）
        PrintStream original = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        System.setOut(new PrintStream(buffer, true, java.nio.charset.StandardCharsets.UTF_8));
        try {
            HelloBean bean = new HelloBean();
            bean.setName(null);
            assertNull(bean.getName());
            bean.show();
        } finally {
            System.setOut(original);
        }
        assertEquals("null" + System.lineSeparator(), buffer.toString(java.nio.charset.StandardCharsets.UTF_8));
    }
}
