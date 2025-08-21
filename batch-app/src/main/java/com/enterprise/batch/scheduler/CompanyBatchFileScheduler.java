package com.enterprise.batch.scheduler;

import com.enterprise.batch.handler.BatchFileHandlerFactory;
import com.enterprise.batch.model.FileType;
import com.enterprise.batch.processor.CompanyBatchFileProcessor;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class CompanyBatchFileScheduler implements BatchFileScheduler
{
    private static final Logger logger = LoggerFactory.getLogger(CompanyBatchFileScheduler.class);
    private static final FileType COMPANY_FILE = FileType.COMPANY;

    @Autowired
    private BatchFileHandlerFactory batchFileHandlerFactory;

    @Autowired
    private CompanyBatchFileProcessor processor;

    @Value("${company.batch.process.enable}")
    private String processEnable;

    @Scheduled(cron = "${company.batch.process.cron}")
    public void scheduleCompanyBatchFileProcessing()
    {
        logger.debug("Company batch file processing scheduler triggered: processEnable={}", processEnable);

        if (StringUtils.equalsAnyIgnoreCase("Y", processEnable))
        {
            processor.init();
        }
        else
        {
            logger.debug("Company batch file processing is disabled");
        }
    }
}
