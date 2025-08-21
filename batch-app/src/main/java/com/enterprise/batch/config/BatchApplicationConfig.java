package com.enterprise.batch.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

@Configuration
public class BatchApplicationConfig
{
    @Bean(name="restClient")
    public RestTemplate restTemplate()
    {
        return new RestTemplate();
    }
}
