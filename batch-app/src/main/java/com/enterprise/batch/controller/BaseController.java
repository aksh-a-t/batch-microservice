package com.enterprise.batch.controller;

import com.enterprise.batch.handler.BatchFileHandlerFactory;
import org.springframework.beans.factory.annotation.Autowired;

public class BaseController
{
    @Autowired
    protected BatchFileHandlerFactory batchFileHandlerFactory;
    // Base Logic
}
