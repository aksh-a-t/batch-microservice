package com.enterprise.batch.parser;

import java.io.InputStream;
import java.util.List;

public abstract class BatchFileParser
{
    public abstract List<List<String>> parseStreamToContent(InputStream fileStream);

    public abstract byte[] parseContentToStream(List<List<String>> content);

}
