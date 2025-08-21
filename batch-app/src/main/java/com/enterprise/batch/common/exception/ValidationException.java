package com.enterprise.batch.common.exception;

public class ValidationException extends BaseException
{
    public ValidationException(BatchError error)
    {
        super(error);
    }
}
