package com.enterprise.batch.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Configuration
@ConfigurationProperties(prefix = "filetypes")
public class FileTypeProperties
{
    private Map<String, String> fileTypes = new HashMap<>();

    public boolean isValidExtension(String fileType, String extension) {
        String extensions = fileTypes.get(fileType.toUpperCase());
        if (extensions == null) {
            return false;
        }
        List<String> allowed = Arrays.asList(extensions.split(","));
        return allowed.contains(extension.toLowerCase());
    }
}
