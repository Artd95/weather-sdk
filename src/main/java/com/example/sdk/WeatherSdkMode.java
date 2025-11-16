package com.example.sdk;

public enum WeatherSdkMode {
    ON_DEMAND,
    POLLING;

     protected WeatherSdkMode next() {
        WeatherSdkMode[] values = values();
        int nextOrdinal = (this.ordinal() + 1) % values.length;
        return values[nextOrdinal];
    }


    public static WeatherSdkMode getMode(String v){
        for (WeatherSdkMode mode : values()){
            if (mode.name().toLowerCase().equals(v.toLowerCase())){
                return mode;
            }
        }
        return WeatherSdkMode.ON_DEMAND;
    }
}
