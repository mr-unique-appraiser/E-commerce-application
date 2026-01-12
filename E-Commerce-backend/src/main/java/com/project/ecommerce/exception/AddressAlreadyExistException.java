package com.project.ecommerce.exception;


public class AddressAlreadyExistException extends Exception{
    public AddressAlreadyExistException(String message){
        super(message);
    }
}
