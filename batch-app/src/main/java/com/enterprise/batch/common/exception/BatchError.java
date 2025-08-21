package com.enterprise.batch.common.exception;

public enum BatchError
{
    INVALID_FILE_TYPE("InvalidFileType", 400, "Invalid Batch File Type"),
    INVALID_FILENAME("InvalidFileName",400,"No File Name or File Provided"),
    FILE_SIZE_MIN("MinFileSize",400,"File Size Less Than Min Size"),
    FILE_SIZE_MAX("MaxFileSize",400,"File Size More Than Max Size"),
    INVALID_FILE_EXTENSION("InvalidFileExtension", 400, "File Extension Not Supported For File Type"),
    UNKNOWN_ERROR("UnknownError",400,"Unknown Error"),
    INVALID_FILE_CONTENT("InvalidFileContent",400,"Invalid File Content"),
    INVALID_ACTION_TYPE("InvalidActionType",400,"Invalid Action Type"),
    INTERNAL_SERVER_ERROR("InternalServerError", 500, "Internal Server Error");


    private final String errorId;

    private final int httpStatusCode;

    private final String message;

    BatchError(String errorId, int code, String message)
    {
        this.errorId = errorId;
        this.httpStatusCode = code;
        this.message = message;
    }

    public String getErrorId(){
        return this.errorId;
    }

    public int getHttpStatusCode(){
        return this.httpStatusCode;
    }

    public String getErrorMessage(){
        return this.message;
    }
}
