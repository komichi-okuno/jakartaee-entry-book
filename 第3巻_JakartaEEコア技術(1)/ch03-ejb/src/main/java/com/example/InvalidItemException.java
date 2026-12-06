package com.example;

import jakarta.ejb.ApplicationException;

/**
 * 呼び出し側に例外のまま伝えるための業務例外。
 * RuntimeException をそのまま投げると EJB コンテナはシステム例外として扱い、
 * EJBException に包んだうえで Stateful Bean のインスタンスを破棄してしまう。
 */
@ApplicationException(rollback = false)
public class InvalidItemException extends RuntimeException {
    public InvalidItemException(String message) {
        super(message);
    }
}
