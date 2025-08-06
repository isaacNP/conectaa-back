package com.example.springproject.exceptions;

public class BusinessException extends Exception {

    public BusinessException() {
    }

    public BusinessException(String msg) {
        super(msg);
    }
}