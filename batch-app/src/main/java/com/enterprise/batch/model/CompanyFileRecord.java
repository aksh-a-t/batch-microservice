package com.enterprise.batch.model;

import org.apache.commons.lang3.StringUtils;

import java.util.List;

public class CompanyFileRecord
{
    public static final int COLUMN_COUNT = 4;

    private static final String ACTION = "Action";

    private String name;

    private String city;

    private String service;

    private String action;

    public CompanyFileRecord(List<String> fileRow)
    {
        this.name = fileRow.get(0);
        this.action = fileRow.get(1);
        this.city = fileRow.get(2);
        this.service = fileRow.get(3);
    }

    public String getName()
    {
        return name;
    }

    public void setName(String name)
    {
        this.name = name;
    }

    public String getCity()
    {
        return city;
    }

    public void setCity(String city)
    {
        this.city = city;
    }

    public String getService()
    {
        return service;
    }

    public void setService(String service)
    {
        this.service = service;
    }

    public String getAction()
    {
        return action;
    }

    public void setAction(String action)
    {
        this.action = action;
    }

    public boolean isHeader()
    {
        return StringUtils.equalsAnyIgnoreCase(this.action, ACTION);
    }

}
