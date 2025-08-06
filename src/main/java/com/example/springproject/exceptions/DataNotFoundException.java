package com.example.springproject.exceptions;

public class DataNotFoundException extends Exception {

    public DataNotFoundException() {
    }

    public DataNotFoundException(String msg) {
        super(msg);
    }
}