package com.enterprise.batch.processor;

import com.enterprise.batch.client.company.CompanyApiClient;
import com.enterprise.batch.client.company.CompanyClientApiFactory;
import com.enterprise.batch.common.exception.BatchError;
import com.enterprise.batch.common.exception.BatchServiceException;
import com.enterprise.batch.model.BatchFile;
import com.enterprise.batch.model.CompanyFileRecord;
import com.enterprise.batch.model.FileType;
import com.enterprise.batch.parser.BatchFileParser;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.*;
import java.util.stream.Collectors;

@Component
public class CompanyBatchFileProcessor extends BatchFileProcessor
{
    public static final FileType COMPANY_FILE_TYPE = FileType.COMPANY;

    private static final Logger logger = LoggerFactory.getLogger(CompanyBatchFileProcessor.class);

    public BlockingQueue<List<BatchFile>> pendingFilesQueue;

    //    public BlockingQueue<String[]> fileReaderQueue = new ArrayBlockingQueue<>(1);
    //        private static final ExecutorService fileReaderExecutor = Executors.newSingleThreadExecutor();

    @Autowired
    @Qualifier("companyExecutor")
    private ExecutorService taskExecutor;

    @Value("${company.batch.process.threads}")
    private int MAX_THREADS;

    @Value("${company.records.process.threads}")
    private int VIRTUAL_THREADS;

    @Autowired
    private CompanyClientApiFactory companyClientApiFactory;

    @PostConstruct
    public void startConsumer()
    {
        logger.info("Starting company batch file processor with {} threads", MAX_THREADS);
        pendingFilesQueue = new ArrayBlockingQueue<>(MAX_THREADS);
        for (int i = 0; i < MAX_THREADS; i++)
        {
            CompletableFuture.supplyAsync(() ->
            {
                process();
                return "SUCCESS";
            }, taskExecutor);
        }
        logger.info("Company batch file processor started successfully");
    }

    public void init()
    {
        if (pendingFilesQueue.size() < MAX_THREADS)
        {
            int availableSlots = MAX_THREADS - pendingFilesQueue.size();
            logger.debug("Initializing batch processor: availableSlots={}", availableSlots);

            List<BatchFile> fileList =
                    batchFileService.pollPendingFilesByStatusSeqUser(COMPANY_FILE_TYPE, availableSlots);

            Map<String, List<BatchFile>> filesByUserId =
                    fileList.stream().collect(Collectors.groupingBy(BatchFile::getUserId));

            logger.info("Queuing files for {} users", filesByUserId.size());

            for (List<BatchFile> files : filesByUserId.values())
            {
                try
                {
                    pendingFilesQueue.put(files);
                    logger.debug("Queued {} files for userId={}", files.size(), files.get(0).getUserId());
                }
                catch (InterruptedException e)
                {
                    logger.error("Thread interrupted while queuing files", e);
                    throw new RuntimeException(e);
                }
                catch (Exception e)
                {
                    logger.error("Error queuing files for processing", e);
                }
            }
        }
        else
        {
            logger.info("Queue Full For Company Processing");
        }
    }

    public void process()
    {
        while(!Thread.currentThread().isInterrupted())
        {
            try
            {
                List<BatchFile> files = pendingFilesQueue.poll(3000, TimeUnit.MILLISECONDS);
                if (files != null)
                {
                    for (BatchFile file : files)
                    {
                        try
                        {
                            processFile(file);
                            logger.info(
                                    "Successfully processed file: id={}, fileName={}, userId={}, s3FileKey={}",
                                    file.getId(), file.getFileName(), file.getUserId(), file.getS3FileKey());
                        }
                        catch (Exception e)
                        {
                            logger.error(
                                    "Failed to process file: id={}, fileName={}, userId={}, s3FileKey={}, error={}",
                                    file.getId(), file.getFileName(), file.getUserId(), file.getS3FileKey(),
                                    e.getMessage(), e);
                            markFileFailed(file);
                        }
                    }
                }
            }
            catch (InterruptedException e)
            {
                logger.info("Thread {} interrupted", Thread.currentThread().getName());
                Thread.currentThread().interrupt();
                break;
            }
            catch (Exception e)
            {
                logger.error("Unexpected error in processing loop", e);
                // Continue Processing Next Files
            }
        }
    }

    public void processFile(BatchFile batchFile)
    {
        long start = System.currentTimeMillis();
        logger.info("Starting file processing: id={}, fileName={}, userId={}, s3FileKey={}",
                batchFile.getId(), batchFile.getFileName(), batchFile.getUserId(), batchFile.getS3FileKey());

        BatchFileParser fileParser = fileParserFactory.getFileParser(batchFile.getFileName());

        List<List<String>> records;
        try (InputStream fileStream = s3FileStorageService.downloadFile(batchFile.getS3FileKey()))
        {
            records = fileParser.parseStreamToContent(fileStream);
            logger.debug("Parsed {} records from file: s3FileKey={}", records.size(),
                    batchFile.getS3FileKey());
        }
        catch (IOException e)
        {
            logger.error("Failed to download/parse file: s3FileKey={}, error={}", batchFile.getS3FileKey(),
                    e.getMessage(), e);
            throw new BatchServiceException(BatchError.INTERNAL_SERVER_ERROR);
        }

        for (int i = 0; i < records.size(); i += VIRTUAL_THREADS)
        {
            List<CompletableFuture<String>> futures = new ArrayList<>();
            int endIndex = Math.min(i + VIRTUAL_THREADS, records.size());
            int startIndex = i;
            while(startIndex < endIndex)
            {
                List<String> row = records.get(startIndex);
                futures.add(CompletableFuture.supplyAsync(() ->
                {
                    processRecord(row);
                    return "Success";
                }, workerExecutor).exceptionally((ex) ->
                {
                    row.addFirst(BatchError.UNKNOWN_ERROR.getErrorMessage());
                    logger.warn("Failed to process record: error={}", ex.getMessage());
                    return "Failed";
                }));
                startIndex++;
            }
            CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();
        }

        byte[] responseFileBytes = fileParser.parseContentToStream(records);

        markFileSuccess(batchFile, responseFileBytes);

        long processingTime = System.currentTimeMillis() - start;
        logger.info("Completed file processing: s3FileKey={}, recordCount={}, processingTimeMs={}",
                batchFile.getS3FileKey(), records.size(), processingTime);

    }

    public void processRecord(List<String> row)
    {
        if (row.size() != CompanyFileRecord.COLUMN_COUNT)
        {
            row.addFirst(BatchError.INVALID_FILE_CONTENT.getErrorMessage());
            return;
        }

        CompanyFileRecord companyRecord = new CompanyFileRecord(row);

        if (companyRecord.isHeader())
        {
            row.addFirst("Response");
            return;
        }

        CompanyApiClient client = companyClientApiFactory.getApiClient(companyRecord.getAction());

        if (client == null)
        {
            row.addFirst(BatchError.INVALID_ACTION_TYPE.getErrorMessage());
            return;
        }

        row.addFirst(client.executeRequest(companyRecord));

    }
}
