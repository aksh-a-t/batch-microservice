package com.enterprise.batch.parser;

import java.io.InputStream;
import java.util.List;

public class ExcelFileParser extends BatchFileParser
{
    @Override
    public List<List<String>> parseStreamToContent(InputStream fileStream)
    {
        return List.of();
    }

    @Override
    public byte[] parseContentToStream(List<List<String>> content)
    {
        return new byte[0];
    }
}
