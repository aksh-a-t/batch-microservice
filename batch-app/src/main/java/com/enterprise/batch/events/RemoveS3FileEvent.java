package com.enterprise.batch.events;

public class RemoveS3FileEvent
{
    private final String key;

    public RemoveS3FileEvent(String key)
    {
        this.key = key;
    }

    public String getS3FileKey()
    {
        return this.key;
    }
}
