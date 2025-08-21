package com.enterprise.batch.client;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.enterprise.batch.common.exception.BatchError;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.web.client.HttpClientErrorException;

public class XMicroServiceClient extends BaseApiClient
{
    private static final Logger logger = LoggerFactory.getLogger(XMicroServiceClient.class);

    private static final String RESPONSE_MSG = "message";

    private static final String EMPTY_RESPONSE = "Unknown Response";

    @Value("${x.insert.endpoint}")
    protected String xInsertUrl;

    @Value("${x.update.endpoint}")
    protected String xUpdateUrl;

    @Value("${x.delete.endpoint}")
    protected String xDeleteUrl;

    @Value("${x.microservice.base.url}")
    private String xBaseUrl;

    public String sendRequest(String uri, HttpMethod method, HttpHeaders headers, String jsonBody)
    {
        String url = xBaseUrl + uri;
        try
        {
            logger.debug("Sending API request: url={}, method={}, bodyLength={}", url, method,
                    jsonBody != null ? jsonBody.length() : 0);

            HttpEntity<String> entity = new HttpEntity<>(jsonBody, headers);
            ResponseEntity<JsonNode> response = restTemplate.exchange(url, method, entity, JsonNode.class);

            String result = createResult(response.getBody());
            logger.debug("API request successful: url={}, method={}, responseLength={}", url, method,
                    result != null ? result.length() : 0);

            return result;
        }
        catch (Exception e)
        {
            logger.info("API request failed: url={}, method={}, error={}", url, method, e.getMessage());
            return createError(e);
        }
    }

    public String createResult(JsonNode responseBody)
    {
        return responseBody.get(RESPONSE_MSG).asText(EMPTY_RESPONSE);
    }

    public String createError(Exception e)
    {
        if (e instanceof HttpClientErrorException)
        {
            String jsonString = ((HttpClientErrorException) e).getResponseBodyAsString();
            //             logger.warn("HTTP client error: statusCode={}, responseBody={}",
            //                       ((HttpClientErrorException) e).getStatusCode(), jsonString);
            try
            {
                return objectMapper.readTree(jsonString).path("message")
                        .asText(BatchError.UNKNOWN_ERROR.getErrorMessage());
            }
            catch (JsonProcessingException ex)
            {
                logger.error("Failed to parse error response JSON: {}", jsonString, ex);
                return BatchError.UNKNOWN_ERROR.getErrorMessage();
            }
        }
        //        logger.error("Non-HTTP error in API call: {}", e.getMessage(), e);
        return BatchError.UNKNOWN_ERROR.getErrorMessage();
    }

    public HttpHeaders jsonHeaders()
    {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        return headers;
    }

}
