package com.enterprise.batch.common.exception;

public class BaseException extends RuntimeException
{
    private final BatchError error;

    BaseException(BatchError error){
        super(error.getErrorMessage());
        this.error = error;
    }

    public BatchError getError(){
        return error;
    }
}
