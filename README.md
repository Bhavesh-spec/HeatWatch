# HeatWatch
Offline-first Android app showing hourly temperature for Ahmedabad and flagging hours at 35 °C or above.

**Stack:** Kotlin, Jetpack Compose, MVVM, Clean Architecture, Hilt, Retrofit, Room, Coroutines, Flow, JUnit.
Data: [Open-Meteo](https://open-meteo.com/).

## Structure
- `domain/` model, hot-hour rule, repository interface
- `data/` Retrofit API, Room, offline-first repository
- `di/` Hilt module
- `ui/` ViewModel and Compose screen
- `src/test/` repository unit tests

## Setup
1. Open the folder in Android Studio (JDK 17, Android SDK 35) and let Gradle sync.
2. Run on a device or emulator (Android 8.0+).
3. Tests: right-click `src/test` > Run Tests.

## Screenshots
Add your own to `screenshots/` after the first run: online, and offline with cached data.

## Interview notes
- **Why Room as source of truth?** The UI works the same online and offline; the network only updates the database.
- **Why `@Transaction`?** Observers never see the table half-replaced.
- **Why `combine` + `stateIn`?** Merges cached data with loading/error into one state. `WhileSubscribed(5000)` survives rotation without restarting collection.
- **Why rethrow `CancellationException`?** Swallowing it breaks structured concurrency.
- **Why a repository interface?** The ViewModel depends on domain, not Retrofit or Room, so it can be faked.
- **Limitations:** one fixed location, no background sync (WorkManager is the next step).
