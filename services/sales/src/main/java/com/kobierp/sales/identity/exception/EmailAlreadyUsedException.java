package com.kobierp.sales.identity.exception;

public class EmailAlreadyUsedException extends RuntimeException{
    public EmailAlreadyUsedException() {
        super("Email Already Exists");
    }
}
