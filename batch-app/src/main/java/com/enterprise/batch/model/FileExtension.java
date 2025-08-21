package com.enterprise.batch.model;

import com.enterprise.batch.common.exception.BatchError;
import com.enterprise.batch.common.exception.ValidationException;

public enum FileExtension
{
    CSV("csv"),
    TEXT("txt"),
    EXCEL("xls");

    private final String value;

    FileExtension(String fileExtension){
        this.value = fileExtension;
    }

    public static FileExtension fromString(String extension) {
        for (FileExtension ext : FileExtension.values()) {
            if (ext.value.equalsIgnoreCase(extension)) {
                return ext;
            }
        }
        throw new ValidationException(BatchError.INVALID_FILE_EXTENSION);
    }


}
