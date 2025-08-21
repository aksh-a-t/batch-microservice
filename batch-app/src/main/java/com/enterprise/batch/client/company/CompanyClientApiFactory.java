package com.enterprise.batch.client.company;

import com.enterprise.batch.common.exception.BatchError;
import com.enterprise.batch.common.exception.BatchServiceException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class CompanyClientApiFactory
{
    @Autowired
    public CompanyInsertApiClient companyInsertApiClient;

    @Autowired
    public CompanyUpdateApiClient companyUpdateApiClient;

    @Autowired
    public CompanyDeleteApiClient companyDeleteApiClient;

    public CompanyApiClient getApiClient(String action)
    {
        return switch (action)
        {
            case "I" -> companyInsertApiClient;
            case "U" -> companyUpdateApiClient;
            case "D" -> companyDeleteApiClient;
            default -> throw new BatchServiceException(BatchError.INTERNAL_SERVER_ERROR);
        };
    }
}
