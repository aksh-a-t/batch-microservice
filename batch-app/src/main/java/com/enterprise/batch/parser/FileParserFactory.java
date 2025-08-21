package com.enterprise.batch.parser;

import com.enterprise.batch.common.exception.BatchError;
import com.enterprise.batch.common.exception.ValidationException;
import com.enterprise.batch.model.FileExtension;
import org.springframework.stereotype.Component;

@Component
public class FileParserFactory
{
    public BatchFileParser getFileParser(String fileName)
    {

        FileExtension extension =
                FileExtension.fromString(fileName.substring(fileName.lastIndexOf(".") + 1).toLowerCase());

        return switch (extension)
        {
            case CSV -> new CsvFileParser();
            case TEXT -> new TextFileParser();
            case EXCEL -> new ExcelFileParser();
            default -> throw new ValidationException(BatchError.INVALID_FILE_TYPE);
        };
    }
}
