package com.enterprise.batch.handler;

import com.enterprise.batch.common.exception.BatchError;
import com.enterprise.batch.common.exception.BatchServiceException;
import com.enterprise.batch.common.exception.BatchStorageServiceException;
import com.enterprise.batch.common.validation.ValidationStrategy;
import com.enterprise.batch.events.RemoveS3FileEvent;
import com.enterprise.batch.model.BatchFile;
import com.enterprise.batch.model.FileWorkflowStatus;
import com.enterprise.batch.model.FileType;
import com.enterprise.batch.model.ServiceContext;
import com.enterprise.batch.service.BatchFileService;
import com.enterprise.batch.service.S3FileStorageService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

public abstract class BatchFileHandler
{
    private static final Logger logger = LoggerFactory.getLogger(BatchFileHandler.class);

    @Autowired
    protected S3FileStorageService s3StorageService;

    @Autowired
    protected BatchFileService batchFileService;

    @Autowired
    protected ApplicationEventPublisher eventPublisher;

    protected ValidationStrategy fileUploadValidationStrategy;

    public static BatchFile buildBatchFile(MultipartFile binaryFile, String userId, FileType fileType)
    {
        BatchFile batchFile = new BatchFile();
        batchFile.setBinaryFile(binaryFile);
        batchFile.setUserId(userId);
        batchFile.setFileType(fileType.getType());
        batchFile.setStatus(FileWorkflowStatus.PENDING.getStatus());
        if (binaryFile != null)
        {
            batchFile.setFileName(binaryFile.getOriginalFilename());
            batchFile.setS3FileKey(
                    batchFile.getFileType() + "/" + userId + "/" + UUID.randomUUID().toString() + "_"
                            + binaryFile.getOriginalFilename());
        }

        return batchFile;
    }

    protected final <T> void handleUpload(ServiceContext<T> ctx, BatchFile batchFile)
    {
        if (!ctx.hasErrors())
        {
            try
            {
                logger.info("Starting file upload process: fileName={}, userId={}, s3FileKey={}, fileSize={}",
                        batchFile.getFileName(), batchFile.getUserId(), batchFile.getS3FileKey(),
                        batchFile.getBinaryFile().getSize());

                s3StorageService.uploadFile(batchFile.getS3FileKey(), batchFile.getBinaryFile().getBytes());
                batchFileService.insertBatchFile(batchFile);
                ctx.addResultList(List.of(batchFile));

                logger.info("File upload completed successfully: fileName={}, userId={}, s3FileKey={}",
                        batchFile.getFileName(), batchFile.getUserId(), batchFile.getS3FileKey());
            }
            catch (BatchServiceException e)
            {
                logger.error(
                        "BatchServiceException during upload: fileName={}, userId={}, s3FileKey={}, error={}",
                        batchFile.getFileName(), batchFile.getUserId(), batchFile.getS3FileKey(),
                        e.getMessage(), e);
                eventPublisher.publishEvent(new RemoveS3FileEvent(batchFile.getS3FileKey()));
                ctx.addError(e);
            }
            catch (BatchStorageServiceException e)
            {
                logger.error("S3 storage error during upload: fileName={}, userId={}, s3FileKey={}, error={}",
                        batchFile.getFileName(), batchFile.getUserId(), batchFile.getS3FileKey(),
                        e.getMessage(), e);
                ctx.addError(e);
            }
            catch (IOException e)
            {
                logger.error("IO error during file upload: fileName={}, userId={}, s3FileKey={}, error={}",
                        batchFile.getFileName(), batchFile.getUserId(), batchFile.getS3FileKey(),
                        e.getMessage(), e);
                ctx.addError(new BatchServiceException(BatchError.INTERNAL_SERVER_ERROR));
            }
        }

    }

    protected <T> void handleUploadValidation(ServiceContext<T> ctx, BatchFile batchFile)
    {
        logger.debug("Starting file validation: fileName={}, userId={}, fileSize={}", batchFile.getFileName(),
                batchFile.getUserId(),
                batchFile.getBinaryFile() != null ? batchFile.getBinaryFile().getSize() : 0);

        this.fileUploadValidationStrategy.validate(ctx, batchFile);
    }

    public abstract <T> void handleUpload(ServiceContext<T> ctx, MultipartFile file, String fileType,
            String user);

    public abstract <T> void handleListGet();

    //        public abstract void handleDownload();

}
