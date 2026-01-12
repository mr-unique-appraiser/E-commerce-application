package com.project.ecommerce.exception;

public class ItemAlreadyExistsInCartException extends Exception{
    public ItemAlreadyExistsInCartException(String message){
        super(message);
    }
}
