package com.enterprise.batch.model;

import com.enterprise.batch.common.exception.BaseException;

import java.util.ArrayList;
import java.util.List;

public class ServiceContext<T>
{

    private final List<T> resultList;

    private final List<BaseException> errorList;

    public ServiceContext()
    {
        super();
        resultList = new ArrayList<>();
        errorList = new ArrayList<>();
    }

    public void addResultList(List list)
    {
        resultList.addAll(list);
    }

    public void addError(BaseException error)
    {
        errorList.add(error);
    }

    public List<T> getResultList()
    {
        return resultList;
    }

    public List<BaseException> getErrorList()
    {
        return errorList;
    }

    public boolean hasErrors()
    {
        if (this.errorList == null)
        {
            return false;
        }
        else
        {
            return !this.errorList.isEmpty();
        }
    }

}
