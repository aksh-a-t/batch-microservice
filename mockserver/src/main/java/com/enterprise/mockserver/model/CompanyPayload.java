package com.enterprise.mockserver.model;

import com.fasterxml.jackson.annotation.JsonProperty;

public class CompanyPayload
{
    @JsonProperty("company-name")
    private String companyName;

    @JsonProperty("company-service")
    private String service;

    @JsonProperty("company-city")
    private String city;

    public String getCompanyName()
    {
        return companyName;
    }

    public void setCompanyName(String companyName)
    {
        this.companyName = companyName;
    }

    public String getService()
    {
        return service;
    }

    public void setService(String service)
    {
        this.service = service;
    }

    public String getCity()
    {
        return city;
    }

    public void setCity(String city)
    {
        this.city = city;
    }

}
