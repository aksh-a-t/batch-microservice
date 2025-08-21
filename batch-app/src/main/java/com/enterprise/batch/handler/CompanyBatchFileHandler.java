package com.enterprise.batch.handler;

import com.enterprise.batch.common.validation.FileInputValidationStrategy;
import com.enterprise.batch.model.BatchFile;
import com.enterprise.batch.model.FileType;
import com.enterprise.batch.model.ServiceContext;
import com.enterprise.batch.common.validation.FileExtensionValidationStrategy;
import com.enterprise.batch.common.validation.FileSizeValidationStrategy;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class CompanyBatchFileHandler extends BatchFileHandler
{
    private static final Logger logger = LoggerFactory.getLogger(CompanyBatchFileHandler.class);

    private static final FileType COMPANY_FILE_TYPE = FileType.COMPANY;

    @Autowired
    private FileExtensionValidationStrategy fileExtensionValidationStrategy;

    @Autowired
    private FileInputValidationStrategy fileInputValidationStrategy;

    @Autowired
    private FileSizeValidationStrategy fileSizeValidationStrategy;

    @PostConstruct
    public void initValidationChain()
    {
        fileInputValidationStrategy.setNextValidationStrategy(fileSizeValidationStrategy);
        fileUploadValidationStrategy = fileInputValidationStrategy;
        logger.info("Company file validation chain initialized successfully");
    }

    @Override
    public <T> void handleUpload(ServiceContext<T> ctx, MultipartFile file, String fileType, String user)
    {
        logger.info("Handling company file upload: fileName={}, fileType={}, userId={}, fileSize={}",
                file.getOriginalFilename(), fileType, user, file.getSize());

        BatchFile batchFile = buildBatchFile(file, user, COMPANY_FILE_TYPE);

        handleUploadValidation(ctx, batchFile);
        handleUpload(ctx, batchFile);

        logger.debug("Company file upload handling completed: fileName={}, userId={}, hasErrors={}",
                file.getOriginalFilename(), user, ctx.hasErrors());
    }

    @Override
    public <T> void handleListGet()
    {
        //        batchFileService.get();
    }

}
