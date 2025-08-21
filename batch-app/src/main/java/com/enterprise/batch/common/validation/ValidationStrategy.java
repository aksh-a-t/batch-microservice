package com.enterprise.batch.common.validation;

import com.enterprise.batch.model.BatchFile;
import com.enterprise.batch.model.ServiceContext;

public abstract class ValidationStrategy
{
    ValidationStrategy nextValidationStrategy;

    public void setNextValidationStrategy(ValidationStrategy nextValidationStrategy){
        this.nextValidationStrategy = nextValidationStrategy;
    }

    public abstract <T> void validate(ServiceContext<T> ctx, BatchFile batchFile);
}
