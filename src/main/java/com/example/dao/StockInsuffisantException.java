package com.example.dao;

public class StockInsuffisantException extends Exception {
    public StockInsuffisantException(String message) {
        super(message);
    }
}