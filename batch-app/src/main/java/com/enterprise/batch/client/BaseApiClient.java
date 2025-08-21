package com.enterprise.batch.client;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.client.RestTemplate;

public abstract class BaseApiClient
{
    @Autowired
    @Qualifier("restClient")
    public RestTemplate restTemplate;

    @Autowired
    public ObjectMapper objectMapper;

}
