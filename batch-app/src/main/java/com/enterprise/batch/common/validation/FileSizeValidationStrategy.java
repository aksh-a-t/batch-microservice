package com.enterprise.batch.common.validation;

import com.enterprise.batch.common.exception.BatchError;
import com.enterprise.batch.common.exception.ValidationException;
import com.enterprise.batch.model.BatchFile;
import com.enterprise.batch.model.ServiceContext;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
@Scope("prototype")
public class FileSizeValidationStrategy extends ValidationStrategy
{
    @Value("${batch.file.max.size}")
    private long maxFileSize;

    @Value("${batch.file.min.size}")
    private long minFileSize;

    @Override
    public <T> void validate(ServiceContext<T> ctx, BatchFile batchFile)
    {
        if (batchFile.getBinaryFile().getSize() < minFileSize)
        {
            ctx.addError(new ValidationException(BatchError.FILE_SIZE_MIN));
            return;
        }
        if (batchFile.getBinaryFile().getSize() > maxFileSize)
        {
            ctx.addError(new ValidationException(BatchError.FILE_SIZE_MAX));
            return;
        }

        if (this.nextValidationStrategy != null)
        {
            this.nextValidationStrategy.validate(ctx, batchFile);
        }

    }
}
