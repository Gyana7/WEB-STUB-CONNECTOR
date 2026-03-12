package com.vis.WebStubApplication.exception;

public class NioServerUnavailableException extends RuntimeException{
    public NioServerUnavailableException(String message) {
        super(message);
    }
}
