package com.enterprise.batch.model;

import com.enterprise.batch.common.exception.BatchError;
import com.enterprise.batch.common.exception.ValidationException;

public enum FileType
{
    COMPANY("Company"),

    PRODUCT("Product");

    private final String type;

    FileType(String type) {
        this.type = type;
    }

    public static FileType fromString(String value) {
        for (FileType fileType : FileType.values()) {
            if (fileType.type.equalsIgnoreCase(value)) {
                return fileType;
            }
        }
        throw new ValidationException(BatchError.INVALID_FILE_TYPE);
    }

    public String getType() {
        return type;
    }
}
