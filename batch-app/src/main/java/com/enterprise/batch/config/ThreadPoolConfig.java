package com.enterprise.batch.config;

import jakarta.annotation.PreDestroy;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Configuration
public class ThreadPoolConfig
{
    @Value("${company.batch.process.threads}")
    private int companyThreadCount;

    private ExecutorService workerThreadExecutor;

    private ExecutorService companyThreadExecutor;

    @Bean(name = "companyExecutor", destroyMethod = "shutdown")
    public ExecutorService companyExecutor()
    {
        // TODO Custom threadPool config "threadname etc" and Graceful shutdown
        this.companyThreadExecutor = Executors.newFixedThreadPool(companyThreadCount);
        return this.companyThreadExecutor;
    }

    @Bean(name = "workerThreadExecutor")
    public ExecutorService workerThreadExecutor()
    {
        this.workerThreadExecutor = Executors.newVirtualThreadPerTaskExecutor();
        //        this.workerThreadExecutor = Executors.newSingleThreadExecutor();
        return this.workerThreadExecutor;
    }

    @PreDestroy
    public void executorCleanup()
    {
        if (companyThreadExecutor != null && !companyThreadExecutor.isShutdown())
        {
            companyThreadExecutor.shutdown();
        }

        if (workerThreadExecutor != null && !workerThreadExecutor.isShutdown())
        {
            workerThreadExecutor.shutdown();
        }
    }

}
