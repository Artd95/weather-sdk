# Weather SDK (Java)

   **Full-featured test SDK for working with the OpenWeather API, including:**
1. ON_DEMAND and POLLING operating modes
2. caching
3. CLI interface
4. color output to the console
5. Docker build
6. error handling and interactive commands

**Requirements**: Java 17+, Maven 3.8+, (optional) Docker Desktop

**Build JAR:**
```bash
mvn clean package -DskipTests
```

**After assembly, the finished file will appear:**
```bash
target/weather-sdk-1.0.0-shaded.jar
```

**Launching a CLI application**

The Weather SDK contains an interactive CLI.

**Запуск:**
```bash
java -jar target/weather-sdk-1.0.0-shaded.jar
```

When starting the application:
1. looks for OPENWEATHER_API_KEY in environment variables
2. looks for SDK_MODE
3. If not, it will prompt you to enter it manually

**Environment variables**

| Variable            | Description              | Example                  |
|---------------------|--------------------------|--------------------------|
| OPENWEATHER_API_KEY | Your API-key OpenWeather | 2fe49fddc008c48c139c8... |
| SDK_MODE            | ON_DEMAND                | POLLING                  |

**Example of launching with variables:**
```bash
OPENWEATHER_API_KEY=[{your_key}] SDK_MODE=[{mode}] java -jar weather-sdk.jar
```

**SDK modes**
1. ON_DEMAND
  - The API request is sent only upon user request
  - The response is stored in the cache for 10 minutes
  - Minimal API load
  - Suitable for CLI and infrequent requests
2. POLLING
  - The SDK runs the ScheduledExecutorService
  - Updates all saved cities every 5 minutes
  - Fast responses from the cache
  - Great for backends and services

**Commands CLI**

Available commands:

| Commands         | Description                         |
|------------------|-------------------------------------|
| weather <city>   | Get weather for a city              |
| cache list       | Show cached cities                  |
| cache clear      | Clear cache                         |
| mode switch      | Toggle mode (ON_DEMAND <-> POLLING) |
| add <key> <mode> | Add new API key                     |
| delete <key>     | Delete API key                      |
| delete current   | Delete current key                  |
| key switch       | Switch active key                   |
| help             | Show this help                      |
| exit             | Quit program                        |

**Start with Docker 🐳**

1. Build a Docker image
```bash
  docker build -t weather-sdk:latest .
```   
2. Start container
```bash
  docker run -it -e OPENWEATHER_API_KEY=[{your_key}] -e SDK_MODE=[{mode}] weather-sdk:latest
```
The -it flag is important - the CLI must be interactive.

**Architecture**

| Class                     | Description                                    |
|---------------------------|------------------------------------------------|
| Launcher                  | CLI-interface                                  |
| ApiKeyValidator           | Validating a user key                          |
| ConsoleColors             | App colors                                     |
| JsonUtils                 | JSON utilities                                 |
| LoaderThread              | Loading animation                              |
| LRUCache                  | Cache                                          |
| OpenWeatherResponseMapper | Response handler                               |
| TestWeatherSdk            | Basic logic: queries, cache, polling           |
| WeatherData               | Request object                                 |
| WeatherSDKException       | Exception                                      |
| WeatherSDKManager         | Creating and deleting SDKs, shutdown scheduler |
| WeatherSDKMode            | Mode (on_demand, polling)                      |

**Closing Down**

To exit:

```bash
 exit
```

The Scheduler will be stopped gracefully, the SDK will be removed, and connections will be released.