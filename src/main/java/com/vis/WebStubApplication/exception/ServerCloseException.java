package com.vis.WebStubApplication.exception;

public class ServerCloseException extends RuntimeException{
    public ServerCloseException(String message) {
        super(message);
    }
}
