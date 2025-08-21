package com.enterprise.batch.client.company;

import com.enterprise.batch.client.XMicroServiceClient;
import com.enterprise.batch.model.CompanyFileRecord;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;

@Component
public class CompanyDeleteApiClient extends XMicroServiceClient implements CompanyApiClient
{
    public String executeRequest(CompanyFileRecord row)
    {
        return sendRequest(xDeleteUrl, HttpMethod.DELETE, jsonHeaders(), "");
    }
}
