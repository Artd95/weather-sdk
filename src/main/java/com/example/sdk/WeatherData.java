package com.example.sdk;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class WeatherData {
    public Map<String, String> weather;
    public Map<String, Double> temperature;
    public Integer visibility;
    public Map<String, Double> wind;
    public Long datetime;
    public Map<String, Long> sys;
    public Integer timezone;
    public String name;
}
