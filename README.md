# Earthquakes Explorer (Android)

A native Android app for browsing recent earthquakes around the world, using live data from the US Geological Survey. Built in 2024 with Kotlin and Jetpack Compose.

I also built the same app in [React Native](https://github.com/Erik2121/earthquakes-explorer-react-native).

**Built with:** Kotlin, Jetpack Compose, Material 3, Navigation Compose, Retrofit, Coroutines, Firebase Authentication

## Features

- **Browse earthquakes** from the past hour, day, week or month, filtered by minimum magnitude.
- **Color-coded severity,** so strong earthquakes stand out in the list.
- **Details** for each earthquake: magnitude, time, review status and tsunami flag.
- **Report an earthquake** you felt, and search reports by place.
- **Accounts** with email and password. Changing the password asks for the current one first.

## How it works

- **Compose and Views together.** Home, details, reports, settings and account are written in Compose. Login and sign-up use XML layouts.
- **Networking** goes through Retrofit with suspend functions called from coroutines.
- **Reports are a mock.** There is no server for them: they are saved on the device in SharedPreferences, starting from three sample entries.
- **Live data** comes from the public [USGS GeoJSON feeds](https://earthquake.usgs.gov/earthquakes/feed/v1.0/geojson.php).

```
app/src/main/java/com/example/earthquakes_explorer_v2/
  MainActivity.kt    opens login or home, depending on the session
  navigation/        bottom bar and routes
  screens/ui/        one package per screen
```

## Run it

You need Android Studio and a device or emulator with Android 7.1 or newer.

1. In the [Firebase console](https://console.firebase.google.com/), create a project, enable **Email/Password** sign-in and add an Android app with the package name `com.example.earthquakes_explorer_v2`.
2. Download `google-services.json` and put it in the `app/` folder. Git ignores it.
3. Open the project in Android Studio and run it.
