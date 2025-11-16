package com.example.sdk.utils;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectWriter;

/**
 *  JSON utilities
 */

public class JsonUtils {
    private JsonUtils(){}

    public static String fullPrettyOutput(String json) throws JsonProcessingException {

        ObjectMapper mapper = new ObjectMapper();
        Object jsonObject = mapper.readValue(json, Object.class);

        ObjectWriter writer = mapper.writerWithDefaultPrettyPrinter();
        String prettyFullJson = writer.writeValueAsString(jsonObject);

        return prettyFullJson;
    }
}
