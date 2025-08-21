package com.enterprise.batch.service;

import com.enterprise.batch.common.exception.BatchError;
import com.enterprise.batch.common.exception.BatchStorageServiceException;
import com.enterprise.batch.model.FileWorkflowStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.core.ResponseBytes;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.*;

import java.io.InputStream;

@Service
public class S3FileStorageService
{
    private static final Logger logger = LoggerFactory.getLogger(S3FileStorageService.class);

    private final S3Client s3Client;

    private final String bucketName;

    public S3FileStorageService(S3Client s3Client, @Value("${aws.s3.bucketName}") String bucketName)
    {
        this.s3Client = s3Client;
        this.bucketName = bucketName;
    }

    public void uploadFile(String s3FileKey, byte[] fileContent)
    {
        try
        {
            logger.info("Uploading file to S3: bucket={}, s3FileKey={}, size={}", bucketName, s3FileKey,
                    fileContent.length);

            // Create the upload request
            PutObjectRequest putObjectRequest =
                    PutObjectRequest.builder().bucket(bucketName).key(s3FileKey).build();

            // Upload the file
            s3Client.putObject(putObjectRequest, RequestBody.fromBytes(fileContent));

            logger.info("Successfully uploaded file to S3: s3FileKey={}", s3FileKey);
        }
        catch (Exception ex)
        {
            logger.error("Failed to upload file to S3: bucket={}, s3FileKey={}, error={}", bucketName,
                    s3FileKey, ex.getMessage(), ex);
            throw new BatchStorageServiceException(BatchError.INTERNAL_SERVER_ERROR);
        }
    }

    public InputStream downloadFile(String s3fileKey)
    {
        try
        {
            logger.debug("Downloading file from S3: bucket={}, s3FileKey={}", bucketName, s3fileKey);

            // Create the download request
            GetObjectRequest getObjectRequest =
                    GetObjectRequest.builder().bucket(bucketName).key(s3fileKey).build();

            // Download the file
            ResponseBytes<GetObjectResponse> objectBytes = s3Client.getObjectAsBytes(getObjectRequest);

            logger.debug("Successfully downloaded file from S3: s3FileKey={}, size={}", s3fileKey,
                    objectBytes.asByteArray().length);
            return objectBytes.asInputStream();
        }
        catch (S3Exception e)
        {
            logger.error("Failed to download file from S3: bucket={}, s3FileKey={}, error={}", bucketName,
                    s3fileKey, e.getMessage(), e);
            throw new BatchStorageServiceException(BatchError.INTERNAL_SERVER_ERROR);
        }
    }

    public void deleteFile(String fileKey)
    {
        try
        {
            logger.info("Deleting file from S3: bucket={}, s3FileKey={}", bucketName, fileKey);

            // Create the delete request
            DeleteObjectRequest deleteObjectRequest =
                    DeleteObjectRequest.builder().bucket(bucketName).key(fileKey).build();

            // Delete the file
            s3Client.deleteObject(deleteObjectRequest);

            logger.info("Successfully deleted file from S3: s3FileKey={}", fileKey);
        }
        catch (S3Exception e)
        {
            logger.error("Failed to delete file from S3: bucket={}, s3FileKey={}, error={}", bucketName,
                    fileKey, e.getMessage(), e);
            throw new BatchStorageServiceException(BatchError.INTERNAL_SERVER_ERROR);
        }
    }

    public final String updateS3FileKey(String s3FileKey, FileWorkflowStatus fileStatus)
    {
        String s3Dir;
        switch (fileStatus)
        {
            case FAILED -> s3Dir = "fail/";
            case SUCCESS -> s3Dir = "done/";
            default -> s3Dir = "";
        }
        return s3FileKey.substring(0, s3FileKey.lastIndexOf("/") + 1) + s3Dir + s3FileKey.substring(
                s3FileKey.lastIndexOf("/") + 1);
    }

}
