package com.enterprise.batch.processor;

import com.enterprise.batch.common.exception.BaseException;
import com.enterprise.batch.common.exception.BatchError;
import com.enterprise.batch.common.exception.BatchServiceException;
import com.enterprise.batch.events.RemoveS3FileEvent;
import com.enterprise.batch.model.BatchFile;
import com.enterprise.batch.model.FileWorkflowStatus;
import com.enterprise.batch.parser.FileParserFactory;
import com.enterprise.batch.service.BatchFileService;
import com.enterprise.batch.service.S3FileStorageService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.ApplicationEventPublisher;

import java.util.concurrent.ExecutorService;

public abstract class BatchFileProcessor
{
    private static final Logger logger = LoggerFactory.getLogger(BatchFileProcessor.class);
    @Autowired
    @Qualifier("workerThreadExecutor")
    protected ExecutorService workerExecutor;

    @Autowired
    protected FileParserFactory fileParserFactory;

    @Autowired
    protected BatchFileService batchFileService;

    @Autowired
    protected S3FileStorageService s3FileStorageService;

    @Autowired
    protected ApplicationEventPublisher eventPublisher;

    public final void markFileFailed(BatchFile batchFile)
    {
        try
        {
            logger.info("Marking file as failed: id={}, fileName={}, userId={}, s3FileKey={}",
                       batchFile.getId(), batchFile.getFileName(), batchFile.getUserId(), batchFile.getS3FileKey());

            batchFile.setStatus(FileWorkflowStatus.FAILED.getStatus());
            batchFile.setS3FileKey(s3FileStorageService.updateS3FileKey(batchFile.getS3FileKey(),
                    FileWorkflowStatus.FAILED));
            //        TODO Move file in S3 to failed directory..
            batchFileService.updateBatchFile(batchFile);

            logger.info("Successfully marked file as failed: id={}, s3FileKey={}",
                       batchFile.getId(), batchFile.getS3FileKey());
        }
        catch (Exception ex)
        {
            logger.error("CRITICAL: Failed to mark file as failed - this may cause thread death: id={}, fileName={}, userId={}, s3FileKey={}, error={}",
                        batchFile.getId(), batchFile.getFileName(), batchFile.getUserId(), batchFile.getS3FileKey(), ex.getMessage(), ex);
            // DO NOT THROW EXCEPTION - this would kill the processing thread
        }
    }

    public final void markFileSuccess(BatchFile batchFile,byte[] responseFileBytes)
    {
        try
        {
            logger.info("Marking file as successful: id={}, fileName={}, userId={}, s3FileKey={}, responseSize={}",
                       batchFile.getId(), batchFile.getFileName(), batchFile.getUserId(), batchFile.getS3FileKey(),
                       responseFileBytes != null ? responseFileBytes.length : 0);

            String updatedS3key = s3FileStorageService.updateS3FileKey(batchFile.getS3FileKey(),
                    FileWorkflowStatus.SUCCESS);

            s3FileStorageService.uploadFile(updatedS3key, responseFileBytes);
            eventPublisher.publishEvent(new RemoveS3FileEvent(batchFile.getS3FileKey()));

            batchFile.setStatus(FileWorkflowStatus.SUCCESS.getStatus());
            batchFile.setS3FileKey(updatedS3key);

            batchFileService.updateBatchFile(batchFile);

            logger.info("Successfully marked file as successful: id={}, s3FileKey={}",
                       batchFile.getId(), batchFile.getS3FileKey());
        }
        catch (BaseException ex)
        {
            logger.error("Failed to mark file as successful: id={}, fileName={}, userId={}, s3FileKey={}, error={}",
                        batchFile.getId(), batchFile.getFileName(), batchFile.getUserId(), batchFile.getS3FileKey(), ex.getMessage(), ex);
            throw new BatchServiceException(BatchError.INTERNAL_SERVER_ERROR);
        }

    }

    public abstract void process();
}
