package com.example.sdk;

import com.example.sdk.utils.ConsoleColors;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.*;

public class TestWeatherSdk {
    private static final String API_URL = "https://api.openweathermap.org/data/2.5/weather";
    private static final int CACHE_SIZE = 10;
    private static final Duration HTTP_TIMEOUT = Duration.ofSeconds(10);
    private static final long FRESHNESS_MINUTES = 10;
    private static final long FRESHNESS_MS = 10 * 60 * 1000L;

    private final String apiKey;
    private WeatherSdkMode mode;
    private final HttpClient httpClient;
    private final LRUCache<String, CachedWeather> cache;
    private ScheduledExecutorService scheduler;
    private final ObjectMapper mapper = new ObjectMapper();

    private static class CachedWeather {
        final WeatherData data;
        final long fetchedAt;
        CachedWeather(WeatherData data, long fetchedAt) {
            this.data = data; this.fetchedAt = fetchedAt;
        }
    }

    TestWeatherSdk(String apiKey, WeatherSdkMode mode) {
        this.apiKey = Objects.requireNonNull(apiKey, "apiKey required");
        this.mode = mode;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(HTTP_TIMEOUT)
                .build();
        this.cache = new LRUCache<>(CACHE_SIZE);
        enableDisableScheduler(mode);
    }

    public WeatherData getWeatherByCity(String city){
        if (city == null || city.isBlank()) throw new WeatherSDKException("city name is required");

        String key = city.trim().toLowerCase(Locale.ROOT);
        CachedWeather cached = cache.get(key);
        long now = System.currentTimeMillis();

        if (cached != null && (now - cached.fetchedAt) < FRESHNESS_MS) {
            return cached.data;
        }

        WeatherData fresh = fetchFromApi(city);
        cache.put(key, new CachedWeather(fresh, now));
        return fresh;
    }

    public void modeSwitch(){
        mode = mode.next();
        enableDisableScheduler(mode);
        System.out.println(ConsoleColors.PURPLE + "Mode switched to: " + ConsoleColors.BOLD +
                ConsoleColors.UNDERLINE + mode + ConsoleColors.RESET);
    }

    private void enableDisableScheduler(WeatherSdkMode mode){
        if (mode == WeatherSdkMode.POLLING) {
            this.scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
                Thread t = new Thread(r, "weather-sdk-poller");
                t.setDaemon(true);
                return t;
            });
            scheduler.scheduleAtFixedRate(this::pollAll, 0, FRESHNESS_MINUTES, TimeUnit.MINUTES);
        } else {
            shutdown();
        }
    }

    protected void shutdown() {
        if (this.scheduler != null && !this.scheduler.isShutdown()) {
            this.scheduler.shutdown();
            try {
                if (!this.scheduler.awaitTermination(5, TimeUnit.SECONDS)) {
                    this.scheduler.shutdownNow();
                }
            } catch (InterruptedException e) {
                scheduler.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }
        this.scheduler = null;
    }

    private void pollAll() {
        try {
            Set<String> keys = cache.keySet();
            for (String k : keys) {
                try {
                    WeatherData fresh = fetchFromApi(k);
                    cache.put(k, new CachedWeather(fresh, System.currentTimeMillis()));
                } catch (Exception e) {
                    System.err.println("Polling update failed for " + k + ": " + e.getMessage());
                }
            }
        } catch (Exception e) {
            System.err.println("PollAll error: " + e.getMessage());
        }
    }

    private WeatherData fetchFromApi(String city){
        try {
            String q = URLEncoder.encode(city, StandardCharsets.UTF_8);
            String uri = API_URL + "?q=" + q + "&appid=" + URLEncoder.encode(apiKey, StandardCharsets.UTF_8) + "&units=metric";
            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create(uri))
                    .timeout(HTTP_TIMEOUT)
                    .GET()
                    .build();

            HttpResponse<String> resp = httpClient.send(req, HttpResponse.BodyHandlers.ofString());
            int code = resp.statusCode();
            String body = resp.body();
            if (code == 200) {
                WeatherData wd = OpenWeatherResponseMapper.map(body);
                return wd;
            } else if (code == 401) {
                throw new WeatherSDKException("Unauthorized: invalid API key");
            } else if (code == 404) {
                throw new WeatherSDKException("City not found: " + city);
            } else {
                throw new WeatherSDKException("HTTP " + code + " from weather API: " + body);
            }
        } catch (IOException | InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new WeatherSDKException("Failed to contact weather API: " + e.getMessage(), e);
        } catch (Exception e) {
            throw new WeatherSDKException("Error fetching weather: " + e.getMessage(), e);
        }
    }

    public String getWeatherJsonByCity(String city){
        WeatherData wd = getWeatherByCity(city);
        try {
            return mapper.writeValueAsString(wd);
        } catch (IOException e) {
            throw new WeatherSDKException("Failed to serialize WeatherData to JSON", e);
        }
    }

    public Set<String> getCachedCities() {
        return cache.keySet();
    }

    public void clearCache() {
        for (String k : cache.keySet()) {
            cache.remove(k);
        }
        System.out.println(ConsoleColors.GREEN + "✅ Cache cleared." + ConsoleColors.RESET);
    }
}
