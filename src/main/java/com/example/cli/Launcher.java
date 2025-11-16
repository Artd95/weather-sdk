package com.example.cli;

import com.example.sdk.WeatherSDKException;
import com.example.sdk.WeatherSdkManager;
import com.example.sdk.WeatherSdkMode;
import com.example.sdk.utils.ConsoleColors;
import com.example.sdk.utils.JsonUtils;
import com.example.sdk.utils.LoaderThread;

import java.util.Scanner;

public class Launcher {

    private static final String HELP = """
            weather <city>   - Get weather for a city
            cache list       - Show cached cities
            cache clear      - Clear cache
            mode switch      - Toggle mode (ON_DEMAND <-> POLLING)
            add <key> <mode> - Add new API key
            delete <key>     - Delete API key
            delete current   - Delete current key
            key switch       - Switch active key
            help             - Show this help
            exit             - Quit program
        """;

    public static void main(String[] args) {
        /**
         * We are trying to take variables from the environment
         */
        String apiKey = System.getenv("OPENWEATHER_API_KEY");
        String modeEnv = System.getenv("SDK_MODE");

        /**
         * If not - check arguments
         */
        if ((apiKey == null || apiKey.isBlank()) && args.length >= 1) {
            apiKey = args[0];
        }
        if ((modeEnv == null || modeEnv.isBlank()) && args.length >= 2) {
            modeEnv = args[1];
        }

        /**
         * If it's still not there, we ask the user.
         */
        Scanner sc = new Scanner(System.in);
        if (apiKey == null || apiKey.isBlank()) {
            System.out.print(ConsoleColors.BRIGHT_CYAN + ConsoleColors.BOLD + "Insert OpenWeather API key: " + ConsoleColors.RESET);
            apiKey = sc.nextLine().trim();
        }
        if (modeEnv == null || modeEnv.isBlank()) {
            System.out.print(ConsoleColors.BRIGHT_CYAN + ConsoleColors.BOLD + "Insert mode (ON_DEMAND / POLLING): " + ConsoleColors.RESET);
            modeEnv = sc.nextLine().trim().toUpperCase();
        }

        WeatherSdkMode mode;
        try {
            mode = WeatherSdkMode.valueOf(modeEnv.toUpperCase());
        } catch (IllegalArgumentException e) {
            System.err.println(ConsoleColors.YELLOW + "⚠️ Incorrect mode. In use " + ConsoleColors.PURPLE + ConsoleColors.UNDERLINE +
                    "ON_DEMAND" + ConsoleColors.RESET + ConsoleColors.YELLOW + " by default." + ConsoleColors.RESET);
            mode = WeatherSdkMode.ON_DEMAND;
        }

        WeatherSdkManager manager = WeatherSdkManager.getInstance();
        manager.setOnlyErrorMessagesMode(false);
        try {
            manager.create(apiKey, mode, true);
        } catch (WeatherSDKException e){
            System.err.println(ConsoleColors.RED + "❌ Error: " + e.getMessage() + ConsoleColors.RESET);
        } finally {
            System.out.println("\n" +  "Available commands:" );
            System.out.println(HELP);

            while (true) {
                System.out.print(ConsoleColors.BRIGHT_CYAN + "> " + ConsoleColors.RESET);
                String input = sc.nextLine().trim();

                if (input.isBlank()) continue;
                String[] parts = input.split("\\s+", 3);
                String command = parts[0].toLowerCase();

                try {
                    switch (command) {
                        case "exit" -> {
                            System.out.println(ConsoleColors.BRIGHT_CYAN + "🛑 Exiting program..." + ConsoleColors.RESET);
                            manager.deleteAll();
                            sc.close();
                            return;
                        }
                        case "help" -> {
                            System.out.println("Available commands:" );
                            System.out.println(HELP);
                        }

                        case "weather" -> {
                            if (parts.length < 2) {
                                System.out.println(ConsoleColors.YELLOW + "⚠️ Please specify a city name." + ConsoleColors.RESET);
                                break;
                            }
                            String city = parts[1];
                            LoaderThread loader = new LoaderThread("Getting weather for " + city);
                            Thread loaderThread = new Thread(loader);
                            loaderThread.start();

                            String json = null;

                            try{
                                json = manager.getActiveSDK().getWeatherJsonByCity(city);
                                json = JsonUtils.fullPrettyOutput(json);
                            } catch (Exception e) {
                                System.err.println(ConsoleColors.RED + "❌ Error: " + e.getMessage() + ConsoleColors.RESET);
                            } finally {
                                loader.stop();
                                loaderThread.join();
                            }

                            if (json != null) {
                                System.out.println(ConsoleColors.BRIGHT_CYAN + "Response:" + ConsoleColors.RESET);
                                System.out.println(ConsoleColors.BRIGHT_YELLOW + json + ConsoleColors.RESET);
                            }
                        }

                        case "cache" -> {
                            if (parts.length < 2) {
                                System.out.println(ConsoleColors.YELLOW + "⚠️ Usage: cache list | cache clear" + ConsoleColors.RESET);
                                break;
                            }
                            switch (parts[1].toLowerCase()) {
                                case "list" -> {
                                    var cities = manager.getActiveSDK().getCachedCities();
                                    if (cities.isEmpty()) {
                                        System.out.println(ConsoleColors.YELLOW + "⚠️ Cache is empty." + ConsoleColors.RESET);
                                    } else {
                                        System.out.println(ConsoleColors.GREEN + "Cached cities: " + cities + ConsoleColors.RESET);
                                    }
                                }
                                case "clear" -> {
                                    manager.getActiveSDK().clearCache();
                                }
                                default -> System.out.println(ConsoleColors.YELLOW + "⚠️ Unknown cache command." + ConsoleColors.RESET);
                            }
                        }

                        case "mode" -> {
                            if (parts.length < 2 || !"switch".equalsIgnoreCase(parts[1])) {
                                System.out.println(ConsoleColors.YELLOW + "⚠️ Usage: mode switch" + ConsoleColors.RESET);
                                break;
                            }
                            manager.getActiveSDK().modeSwitch();
                        }

                        case "add" -> {
                            if (parts.length < 3) {
                                System.out.println(ConsoleColors.YELLOW + "⚠️ Please enter correct data." + ConsoleColors.RESET);
                                break;
                            }
                            manager.create(parts[1], WeatherSdkMode.getMode(parts[2]), false);
                        }

                        case "delete" -> {
                            if (parts.length < 2) {
                                System.out.println(ConsoleColors.YELLOW + "⚠️ Please enter correct data." + ConsoleColors.RESET);
                                break;
                            }
                            switch (parts[1].toLowerCase()) {
                                case "current" -> {
                                    manager.deleteCurrent();
                                }
                                default -> {
                                    manager.delete(parts[1].toLowerCase());
                                }
                            }
                        }

                        case "key" -> {
                            if (parts.length < 2 || !"switch".equalsIgnoreCase(parts[1])) {
                                System.out.println(ConsoleColors.YELLOW + "⚠️ Usage: key switch" + ConsoleColors.RESET);
                                break;
                            }
                            manager.keySwitch();
                        }

                        default -> System.out.println(ConsoleColors.YELLOW + "⚠️ Unknown command. Type 'help' for options." + ConsoleColors.RESET);

                    }
                } catch (Exception e) {
                    System.err.println(ConsoleColors.RED + "❌ Error: " + e.getMessage() + ConsoleColors.RESET);
                }
            }
        }
    }
}
