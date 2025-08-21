package com.enterprise.batch.model;

public class BatchFileResponse
{

    private final String name;

    private final String fileType;

    private final String userId;

    private final String status;

    private final String message;

    BatchFileResponse(Builder builder)
    {
        this.name = builder.name;
        this.fileType = builder.fileType;
        this.userId = builder.userId;
        this.status = builder.status;
        this.message = builder.message;
    }

    public String getName()
    {
        return name;
    }

    public String getFileType()
    {
        return fileType;
    }

    public String getUserId()
    {
        return userId;
    }

    public String getStatus()
    {
        return status;
    }

    public String getMessage()
    {
        return message;
    }

    public static class Builder
    {
        private String name;

        private String fileType;

        private String userId;

        private String status;

        private String message;

        public Builder name(String name)
        {
            this.name = name;
            return this;
        }

        public Builder fileType(String fileType)
        {
            this.fileType = fileType;
            return this;
        }

        public Builder userId(String userId)
        {
            this.userId = userId;
            return this;
        }

        public Builder status(String status)
        {
            this.status = status;
            return this;
        }

        public Builder message(String message)
        {
            this.message = message;
            return this;
        }

        public BatchFileResponse build()
        {
            return new BatchFileResponse(this);
        }
    }

}
