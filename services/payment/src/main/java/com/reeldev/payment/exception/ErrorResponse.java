package com.reeldev.payment.exception;

import org.springframework.http.HttpStatus;

//Single error body for every failure: { status, error, message }.
public record ErrorResponse(int status, String error, String message) {

    public static ErrorResponse of(HttpStatus status, String message) {
        return new ErrorResponse(status.value(), status.getReasonPhrase(), message);
    }
}