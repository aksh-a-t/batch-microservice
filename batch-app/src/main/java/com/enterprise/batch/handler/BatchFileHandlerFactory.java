package com.enterprise.batch.handler;

import com.enterprise.batch.common.exception.BatchError;
import com.enterprise.batch.common.exception.ValidationException;
import com.enterprise.batch.model.FileType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class BatchFileHandlerFactory
{
    @Autowired
    private CompanyBatchFileHandler companyBatchFileHandler;

    public BatchFileHandler getBatchFileHandler(String fileType) {

        FileType type = FileType.fromString(fileType);

        return switch (type) {
            case COMPANY -> companyBatchFileHandler;
//            case PRODUCT -> new ProductBatchFileHandler();
            default -> throw new ValidationException(BatchError.INVALID_FILE_TYPE);
        };
    }
}
