package com.enterprise.batch.events;

import com.enterprise.batch.service.S3FileStorageService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Component
public class RemoveS3FileNotifier
{
    private static final Logger logger = LoggerFactory.getLogger(RemoveS3FileNotifier.class);
    @Autowired
    private S3FileStorageService storageService;

    @Async
    @EventListener
    public void handleS3FileDelete(RemoveS3FileEvent event){
        storageService.deleteFile(event.getS3FileKey());
        logger.info("S3 file removal event triggered: s3FileKey={}", event.getS3FileKey());
    }
}
