package com.example.sdk.utils;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/**
 * Validating user API key
 */

public class ApiKeyValidator {

    private static final String TEST_CITY = "London";

    public static boolean isApiKeyValid(String apiKey) {
        try {
            HttpClient client = HttpClient.newBuilder()
                    .connectTimeout(Duration.ofSeconds(5))
                    .build();

            String uri = String.format(
                    "https://api.openweathermap.org/data/2.5/weather?q=%s&appid=%s",
                    TEST_CITY, apiKey
            );

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(uri))
                    .timeout(Duration.ofSeconds(5))
                    .GET()
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            return response.statusCode() == 200;
        } catch (Exception e) {
            System.err.println(ConsoleColors.RED + ConsoleColors.BOLD + ConsoleColors.UNDERLINE +
                    "Key verification error: " + ConsoleColors.RESET + e.getMessage());
            return false;
        }
    }
}
