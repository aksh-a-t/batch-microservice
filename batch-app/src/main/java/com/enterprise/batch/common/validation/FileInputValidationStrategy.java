package com.enterprise.batch.common.validation;

import com.enterprise.batch.common.exception.BatchError;
import com.enterprise.batch.common.exception.ValidationException;
import com.enterprise.batch.model.BatchFile;
import com.enterprise.batch.model.ServiceContext;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
@Scope("prototype")
public class FileInputValidationStrategy extends ValidationStrategy
{
    private static final Logger logger = LoggerFactory.getLogger(FileInputValidationStrategy.class);
    @Override
    public <T> void validate(ServiceContext<T> ctx, BatchFile batchFile)
    {
        logger.debug("Validating file input: fileName={}, userId={}",
                    batchFile.getFileName(), batchFile.getUserId());

        if (StringUtils.isBlank(batchFile.getFileName()))
        {
            logger.warn("File validation failed - invalid filename: fileName={}, userId={}",
                       batchFile.getFileName(), batchFile.getUserId());
            ctx.addError(new ValidationException(BatchError.INVALID_FILENAME));
        }
        else
        {
            logger.debug("File input validation passed: fileName={}, userId={}",
                        batchFile.getFileName(), batchFile.getUserId());
            if (this.nextValidationStrategy != null)
            {
                this.nextValidationStrategy.validate(ctx, batchFile);
            }
        }
    }
}
