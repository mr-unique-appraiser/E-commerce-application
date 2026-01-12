package com.project.ecommerce.exception;

public class InsufficientStockException extends Exception {
    public InsufficientStockException(String message){
        super(message);
    }
}
