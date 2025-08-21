package com.enterprise.batch.service;

import com.enterprise.batch.common.exception.BatchError;
import com.enterprise.batch.common.exception.BatchServiceException;
import com.enterprise.batch.model.BatchFile;
import com.enterprise.batch.model.FileType;
import com.enterprise.batch.model.FileWorkflowStatus;
import com.enterprise.batch.repository.BatchFileRepository;
import com.enterprise.batch.repository.PermissionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class BatchFileService
{
    private static final Logger logger = LoggerFactory.getLogger(BatchFileService.class);
    @Autowired
    private BatchFileRepository batchFileRepository;

    @Autowired
    private PermissionRepository permissionRepository;

    @Transactional
    public void insertBatchFile(BatchFile batchFile)
    {
        try
        {
            logger.info("Inserting batch file: fileName={}, userId={}, s3FileKey={}", batchFile.getFileName(),
                    batchFile.getUserId(), batchFile.getS3FileKey());
            batchFileRepository.save(batchFile);
        }
        catch (Exception ex)
        {
            logger.error("Failed to insert batch file: fileName={}, userId={}, error={}",
                    batchFile.getFileName(), batchFile.getUserId(), ex.getMessage(), ex);
            throw new BatchServiceException(BatchError.INTERNAL_SERVER_ERROR);
        }
    }

    @Transactional
    public void updateBatchFile(BatchFile batchFile)
    {
        try
        {
            logger.info("Updating batch file: id={}, fileName={}, userId={}, status={}", batchFile.getId(),
                    batchFile.getFileName(), batchFile.getUserId(), batchFile.getStatus());
            batchFileRepository.save(batchFile);
        }
        catch (Exception ex)
        {
            logger.error("Failed to update batch file: id={}, fileName={}, error={}", batchFile.getId(),
                    batchFile.getFileName(), ex.getMessage(), ex);
            throw new BatchServiceException(BatchError.INTERNAL_SERVER_ERROR);
        }
    }

    //    @Transactional
    //    public void get(){
    //        try{
    //            logger.debug("Fetching batch file with id=1");
    //            Optional<BatchFile> list = batchFileRepository.findById(1L);
    //            System.out.println(list);
    //        }
    //        catch (Exception e)
    //        {
    //            logger.error("Failed to fetch batch file with id=1: {}", e.getMessage(), e);
    //            throw new RuntimeException(e);
    //        }
    //    }

    @Transactional
    public List<BatchFile> pollPendingFilesByStatusSeqUser(FileType fileType, int userLimit)
    {
        logger.info("Polling pending files: fileType={}, userLimit={}", fileType.getType(), userLimit);

        //TODO Rename it to syncDB
        permissionRepository.findById(1);
        List<String> userList = batchFileRepository.findUserIdForPendingFiles(fileType.getType(), userLimit);
        logger.debug("Found {} users with pending files", userList.size());

        List<BatchFile> fileList =
                batchFileRepository.findFirst2BatchFilesPerUser(userList, fileType.getType());
        logger.info("Found {} pending files for processing", fileList.size());

        List<Long> idList = fileList.stream().map(BatchFile::getId).toList();

        batchFileRepository.updateBatchFileStatus(FileWorkflowStatus.PROCESSING.getStatus(), idList);
        logger.info("Updated {} files to PROCESSING status", idList.size());

        return fileList;
    }

}
