package com.example;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.Set;
import jakarta.faces.convert.ConverterException;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

class UserBeanValidationTest {

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();
    private final DateConverter converter = new DateConverter();

    @Test
    void validNameHasNoViolation() {
        UserBean bean = new UserBean();
        bean.setName("山田太郎");
        assertTrue(validator.validate(bean).isEmpty());
    }

    @Test
    void invalidNullNameIsRejected() {
        Set<ConstraintViolation<UserBean>> v = validator.validate(new UserBean());
        assertEquals(1, v.size());
        assertEquals("name", v.iterator().next().getPropertyPath().toString());
    }

    @Test
    void invalidTooLongNameIsRejected() {
        UserBean bean = new UserBean();
        bean.setName("あ".repeat(21));
        assertEquals(1, validator.validate(bean).size());
    }

    @Test
    void maxLengthNameIsAccepted() {
        UserBean bean = new UserBean();
        bean.setName("あ".repeat(20));
        assertTrue(validator.validate(bean).isEmpty());
    }

    @Test
    void converterParsesDate() {
        assertEquals(LocalDate.of(2024, 1, 31), converter.getAsObject(null, null, "2024-01-31"));
        assertEquals("2024-01-31", converter.getAsString(null, null, LocalDate.of(2024, 1, 31)));
    }

    @Test
    void converterBlankReturnsNull() {
        assertNull(converter.getAsObject(null, null, "  "));
    }

    @Test
    void invalidDateFormatThrowsConverterException() {
        assertThrows(ConverterException.class, () -> converter.getAsObject(null, null, "2024/01/31"));
    }

    @Test
    void invalidNonexistentDateThrowsConverterException() {
        assertThrows(ConverterException.class, () -> converter.getAsObject(null, null, "2024-02-30"));
    }
}
