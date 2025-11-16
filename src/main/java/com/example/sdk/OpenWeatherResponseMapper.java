package com.example.sdk;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class OpenWeatherResponseMapper {
    private static final ObjectMapper MAPPER = new ObjectMapper();

    protected static WeatherData map(String json) throws IOException {
        JsonNode root = MAPPER.readTree(json);
        WeatherData wd = new WeatherData();

        JsonNode weatherArr = root.path("weather");
        if (weatherArr.isArray() && weatherArr.size() > 0) {
            JsonNode w = weatherArr.get(0);
            Map<String,String> wm = new HashMap<>();
            wm.put("main", w.path("main").asText(null));
            wm.put("description", w.path("description").asText(null));
            wd.weather = wm;
        }

        JsonNode main = root.path("main");
        Map<String,Double> temp = new HashMap<>();
        if (!main.isMissingNode()) {
            temp.put("temp", main.path("temp").isNumber() ? main.path("temp").doubleValue() : null);
            temp.put("feels_like", main.path("feels_like").isNumber() ? main.path("feels_like").doubleValue() : null);
            wd.temperature = temp;
        }

        wd.visibility = root.path("visibility").isInt() ? root.path("visibility").intValue() : null;

        JsonNode wind = root.path("wind");
        if (!wind.isMissingNode()) {
            Map<String,Double> windMap = new HashMap<>();
            windMap.put("speed", wind.path("speed").isNumber() ? wind.path("speed").doubleValue() : null);
            wd.wind = windMap;
        }

        wd.datetime = root.path("dt").isLong() ? root.path("dt").longValue() : (root.path("dt").isInt() ? (long)root.path("dt").intValue() : null);

        JsonNode sys = root.path("sys");
        if (!sys.isMissingNode()) {
            Map<String,Long> sysMap = new HashMap<>();
            if (sys.path("sunrise").isLong() || sys.path("sunrise").isInt()) sysMap.put("sunrise", sys.path("sunrise").longValue());
            if (sys.path("sunset").isLong() || sys.path("sunset").isInt()) sysMap.put("sunset", sys.path("sunset").longValue());
            wd.sys = sysMap;
        }

        wd.timezone = root.path("timezone").isInt() ? root.path("timezone").intValue() : null;
        wd.name = root.path("name").asText(null);

        return wd;
    }
}
