package com.enterprise.batch.common.validation;

import com.enterprise.batch.common.exception.BatchError;
import com.enterprise.batch.common.exception.ValidationException;
import com.enterprise.batch.config.FileTypeProperties;
import com.enterprise.batch.model.BatchFile;
import com.enterprise.batch.model.ServiceContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
@Scope("prototype")
public class FileExtensionValidationStrategy extends ValidationStrategy
{
    private static final Logger logger = LoggerFactory.getLogger(FileExtensionValidationStrategy.class);
    @Autowired
    private FileTypeProperties fileTypeProperties;

    @Override
    public <T> void validate(ServiceContext<T> ctx, BatchFile batchFile)
    {
        String fileExtension =
                batchFile.getFileName().substring(batchFile.getFileName().lastIndexOf(".") + 1).toLowerCase();
        
        logger.debug("Validating file extension: fileName={}, userId={}, fileType={}, extension={}", 
                    batchFile.getFileName(), batchFile.getUserId(), batchFile.getFileType(), fileExtension);
        
        if (!fileTypeProperties.isValidExtension(batchFile.getFileType(), fileExtension))
        {
            logger.warn("File extension validation failed: fileName={}, userId={}, fileType={}, extension={}", 
                       batchFile.getFileName(), batchFile.getUserId(), batchFile.getFileType(), fileExtension);
            ctx.addError(new ValidationException(BatchError.INVALID_FILE_EXTENSION));
        }
        else
        {
            logger.debug("File extension validation passed: fileName={}, userId={}, extension={}", 
                        batchFile.getFileName(), batchFile.getUserId(), fileExtension);
            if (this.nextValidationStrategy != null)
            {
                this.nextValidationStrategy.validate(ctx, batchFile);
            }
        }

    }
}
