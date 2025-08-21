package com.enterprise.batch.parser;

import java.io.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class TextFileParser extends BatchFileParser
{
    private static final String DELIMITER = ",";

    //    private static final int chunkSize = 1000;

    @Override
    public List<List<String>> parseStreamToContent(InputStream fileStream)
    {
        List<List<String>> records = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(fileStream)))
        {
            String line;
            //            int lineCount=0;
            while((line = reader.readLine()) != null)
            {
                List<String> row = new ArrayList<>(Arrays.asList(line.trim().split(DELIMITER)));
                records.add(row);
            }
        }
        catch (IOException ex)
        {
            // LOG
        }

        return records;
    }

    @Override
    public byte[] parseContentToStream(List<List<String>> content)
    {
        StringBuilder contentSb = new StringBuilder();
        for (List<String> row : content)
        {
            contentSb.append(String.join(",", row)).append("\n");
        }

        return contentSb.toString().getBytes();

    }
}
