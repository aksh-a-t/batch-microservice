package com.enterprise.batch.common.exception;

public class BatchStorageServiceException extends BaseException
{
    public BatchStorageServiceException(BatchError error){
        super(error);
    }
}
