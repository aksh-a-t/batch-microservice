package com.enterprise.batch.client.company;

import com.enterprise.batch.model.CompanyFileRecord;

public interface CompanyApiClient
{
    public String executeRequest(CompanyFileRecord row);
}
