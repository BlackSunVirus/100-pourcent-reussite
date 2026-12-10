package com.reussite.app.exception;

public class FreeMobileApiException extends RuntimeException {
    private final int statusCode;

    public FreeMobileApiException(int statusCode, String message) {
        super(message);
        this.statusCode = statusCode;
    }

    public int getStatusCode() {
        return statusCode;
    }
}

