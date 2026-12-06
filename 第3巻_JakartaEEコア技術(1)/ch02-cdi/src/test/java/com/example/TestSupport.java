package com.example;

import java.lang.reflect.Field;

// @Inject されるはずのフィールドに、テスト用の値を直接入れる（CDI コンテナなしでテストするため）
final class TestSupport {
    private TestSupport() {
    }

    static void inject(Object target, String fieldName, Object value) throws ReflectiveOperationException {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }
}
