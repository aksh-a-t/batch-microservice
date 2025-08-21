package com.enterprise.batch.common.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class GlobalExceptionControllerAdvice
{
    @ExceptionHandler
    public ResponseEntity batchException(HttpServletRequest req, BaseException ex){
        return ResponseEntity.status(ex.getError().getHttpStatusCode()).body(ex.getError().getErrorMessage());
    }
}
