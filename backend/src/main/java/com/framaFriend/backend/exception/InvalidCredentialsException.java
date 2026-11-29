package com.framaFriend.backend.exception;

public class InvalidCredentialsException extends RuntimeException {

    public InvalidCredentialsException(String messsage){
        super(messsage);
    }
    
}
