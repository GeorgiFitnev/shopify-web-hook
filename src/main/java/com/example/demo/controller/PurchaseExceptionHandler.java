package com.example.demo.controller;

import com.example.demo.service.PurchaseConflictException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class PurchaseExceptionHandler {

    @ExceptionHandler(PurchaseConflictException.class)
    public ProblemDetail handlePurchaseConflict(PurchaseConflictException exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, exception.getMessage());
    }
}
