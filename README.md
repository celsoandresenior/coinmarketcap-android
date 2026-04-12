# Coin Exchange App

Android app built with Kotlin and Jetpack Compose using a simple MVC-style architecture where `ViewModel`s act as controllers.

## Setup

1. Add your CoinMarketCap key to `~/.gradle/gradle.properties` or set it as a `COINMARKETCAP_API_KEY` environment variable:

```properties
COINMARKETCAP_API_KEY=your_api_key_here
```

2. Make sure your Android SDK is installed.
3. Run:

```powershell
.\gradlew test
.\gradlew assembleDebug
```

## Features

- Exchange list backed by CoinMarketCap
- Exchange detail screen
- Repository + controller unit tests with MockK
