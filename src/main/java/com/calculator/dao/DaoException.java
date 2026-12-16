package com.calculator.dao;

public class DaoException extends RuntimeException {
    public DaoException(String message, Throwable error) {
        super(message, error);
    }
}
