package com.enterprise.batch.common.exception;

public class BatchServiceException extends BaseException
{
    public BatchServiceException(BatchError error){
        super(error);
    }
}
