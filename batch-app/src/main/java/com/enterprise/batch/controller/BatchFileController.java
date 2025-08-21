package com.enterprise.batch.controller;

import com.enterprise.batch.handler.BatchFileHandler;
import com.enterprise.batch.model.BatchFile;
import com.enterprise.batch.model.BatchFileResponse;
import com.enterprise.batch.model.ServiceContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
public class BatchFileController extends BaseController
{
    private static final Logger logger = LoggerFactory.getLogger(BatchFileController.class);
    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<BatchFileResponse> uploadFile(@RequestPart("file") MultipartFile file,
            @RequestParam String fileType, @RequestParam String user)
    {
        logger.info("File upload request: fileName={}, fileType={}, userId={}, fileSize={}",
                   file.getOriginalFilename(), fileType, user, file.getSize());

        BatchFileHandler batchHandler = batchFileHandlerFactory.getBatchFileHandler(fileType);
        ServiceContext<BatchFile> ctx = new ServiceContext<>();
        batchHandler.handleUpload(ctx, file, fileType,user);

        ResponseEntity<BatchFileResponse> response = buildUploadResponse(ctx);
        logger.info("File upload completed: fileName={}, userId={}, status={}",
                   file.getOriginalFilename(), user, response.getStatusCode());

        return response;
    }

//    @GetMapping(value = "/find")
//    public void listFiles(@RequestParam String fileType)
//    {
//        logger.info("List files request: fileType={}", fileType);
//        BatchFileHandler batchHandler = batchFileHandlerFactory.getBatchFileHandler(fileType);
//        batchHandler.handleListGet();
//        logger.debug("List files request completed: fileType={}", fileType);
//    }

    private ResponseEntity<BatchFileResponse> buildUploadResponse(ServiceContext<BatchFile> ctx)
    {
        if (!ctx.hasErrors())
        {
            BatchFileResponse.Builder responseBuilder = new BatchFileResponse.Builder();
            BatchFile file = ctx.getResultList().getFirst();
            BatchFileResponse response = responseBuilder.name(file.getFileName()).fileType(file.getFileType())
                    .message("Created Successfully").build();
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        }
        else
        {
            throw ctx.getErrorList().getFirst();
        }
    }
}
