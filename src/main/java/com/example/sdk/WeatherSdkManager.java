package com.example.sdk;

import com.example.sdk.utils.ApiKeyValidator;
import com.example.sdk.utils.ConsoleColors;
import com.example.sdk.utils.LoaderThread;

import java.util.ArrayList;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class WeatherSdkManager {
    private static WeatherSdkManager INSTANCE = null;
    private final Map<String, TestWeatherSdk> instances = new ConcurrentHashMap<>();
    private boolean onlyErrorMessagesMode = true;
    private String activeSdk = null;

    private WeatherSdkManager() {}

    public static WeatherSdkManager getInstance() {
        if (INSTANCE == null) {
            INSTANCE = new WeatherSdkManager();
        }
        return INSTANCE;
    }

    public void create(String apiKey, WeatherSdkMode mode) {
        create(apiKey, mode, false);
    }
    public void create(String apiKey, WeatherSdkMode mode, boolean isStart) {

        if (isStart && onlyErrorMessagesMode){
            System.out.println(ConsoleColors.BRIGHT_CYAN +
                    """
                            ===============================================
                                        🌦️  TestWeatherSdk v1.0
                                    Java Weather SDK Initialization
                            ===============================================
                            """
                    + ConsoleColors.RESET
            );
        }

        LoaderThread loader = null;
        Thread loaderThread = null;

        if (onlyErrorMessagesMode) {
            loader = new LoaderThread("Initializing SDK");
            loaderThread = new Thread(loader);
            loaderThread.start();
        }

        Objects.requireNonNull(apiKey, "apiKey required");

        if (!ApiKeyValidator.isApiKeyValid(apiKey)) {
            throw new WeatherSDKException(ConsoleColors.YELLOW + "❌ Wrong API key OpenWeather. Check and try again." + ConsoleColors.RESET);
        }

        instances.computeIfAbsent(apiKey, k -> new TestWeatherSdk(k, mode));
        activeSdk = apiKey;

        if (onlyErrorMessagesMode) {
            loader.stop();

            try {
                loaderThread.join();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }

            if (isStart) {
                System.out.println(ConsoleColors.BRIGHT_CYAN + "✅ SDK starting in " +
                        ConsoleColors.PURPLE + ConsoleColors.UNDERLINE + mode +
                        ConsoleColors.RESET + ConsoleColors.BRIGHT_CYAN + " mode" +
                        ConsoleColors.RESET
                );
            } else {
                System.out.println(ConsoleColors.BRIGHT_CYAN + "✅ New SDK adding in " +
                        ConsoleColors.PURPLE + ConsoleColors.UNDERLINE + mode +
                        ConsoleColors.RESET + ConsoleColors.BRIGHT_CYAN + " mode" +
                        ConsoleColors.RESET
                );
            }
        }
    }

    public TestWeatherSdk getActiveSDK() {
        if (activeSdk == null){
            throw new WeatherSDKException("No active Api key");
        }
        return instances.get(activeSdk);
    }

    public TestWeatherSdk deleteCurrent() {
        if (activeSdk == null){
            throw new WeatherSDKException("No active SDK.");
        }

        TestWeatherSdk sdk = getActiveSDK();
        instances.remove(activeSdk);

        if (sdk != null) {
            sdk.shutdown();
        }

        if (instances.keySet().iterator().hasNext()){
            activeSdk = instances.keySet().iterator().next();
            return instances.get(activeSdk);
        } else {
            activeSdk = null;
            return null;
        }
    }

    public void delete(String key) {
        if (key == null || key.isEmpty()){
            throw new WeatherSDKException("No api keys.");
        }
        if (activeSdk == null){
            throw new WeatherSDKException("No active SDK.");
        }

        if (key.equals(activeSdk)) {
            deleteCurrent();
        }

        if (exists(key)) {
            TestWeatherSdk sdk = instances.get(key);
            instances.remove(key);

            if (sdk != null) {
                sdk.shutdown();
            }
        } else {
            throw new WeatherSDKException("This API key don't exist.");
        }
    }

    public void deleteAll() {
        instances.values().stream().forEach(v -> {if (v != null)v.shutdown();});
        instances.clear();
        activeSdk = null;
    }

    public boolean exists(String apiKey) {
        return instances.containsKey(apiKey);
    }

    public void keySwitch(){
        if (activeSdk == null){
            throw new WeatherSDKException("No active Api key");
        } else {
            if (instances.values().size() < 2) {
                System.out.println(ConsoleColors.BRIGHT_YELLOW + "⚠️ Don't switch active key" + ConsoleColors.RESET
                );
            } else {
                ArrayList<TestWeatherSdk> sdks = (ArrayList<TestWeatherSdk>) instances.values().stream().collect(Collectors.toList());
                int index = sdks.indexOf(instances.get(activeSdk));
                if (sdks.size() - 1 == index) {
                    activeSdk = instances.keySet().stream().collect(Collectors.toList()).get(0);
                } else {
                    activeSdk = instances.keySet().stream().collect(Collectors.toList()).get(index + 1);
                }
                System.out.println(ConsoleColors.BRIGHT_CYAN + "✅ Switch active key to " +
                        ConsoleColors.PURPLE + ConsoleColors.UNDERLINE + activeSdk +
                        ConsoleColors.RESET
                );
            }
        }
    }

    public void setOnlyErrorMessagesMode(boolean value){
        onlyErrorMessagesMode = value;
    }

}
