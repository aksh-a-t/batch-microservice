package com.enterprise.batch.client.company;

import com.enterprise.batch.client.XMicroServiceClient;
import com.enterprise.batch.common.exception.BatchError;
import com.enterprise.batch.model.CompanyFileRecord;
import com.fasterxml.jackson.core.JsonProcessingException;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;

@Component
public class CompanyInsertApiClient extends XMicroServiceClient implements CompanyApiClient
{
    public String executeRequest(CompanyFileRecord row)
    {
        try
        {
            XCompanyApiPayload payload = preparePayload(row);
            String payloadString = objectMapper.writeValueAsString(payload);
            return sendRequest(xInsertUrl, HttpMethod.POST, jsonHeaders(), payloadString);
        }
        catch (JsonProcessingException e)
        {
            return BatchError.INTERNAL_SERVER_ERROR.getErrorMessage();
        }
    }

    private XCompanyApiPayload preparePayload(CompanyFileRecord row)
    {
        XCompanyApiPayload payload = new XCompanyApiPayload();
        payload.setCity(row.getCity());
        payload.setCompanyName(row.getName());
        payload.setService(row.getService());
        return payload;
    }
}
