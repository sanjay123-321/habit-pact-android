# Habit Pact — Android

A Kotlin + Jetpack Compose Android app for Habit Pact. Pair up with a partner on a shared habit and
track your streak together. The streak only grows on days you both check in, and it resets for both
of you if either one misses a day.

## Features
- Sign up and sign in (JWT from the Spring Boot backend, kept in DataStore so you stay signed in)
- List of your pacts with the current streak and who has checked in today
- Daily check-in button (one check-in per person per day)
- Start a new pact with a partner by username
- Error handling for offline / server errors and expired sessions

## Tech stack
- Kotlin, Jetpack Compose, Material 3
- Navigation Compose
- MVVM with ViewModel + StateFlow
- Retrofit + OkHttp (auth interceptor adds the JWT)
- DataStore Preferences
- JUnit unit tests

## Project structure
```
app/src/main/java/com/habitpact/android/
├── data/
│   ├── local/TokenStore.kt          # saves the JWT + username
│   ├── remote/                      # Retrofit API, DTOs, auth interceptor
│   └── repository/                  # AuthRepository, PactRepository, error handling
├── ui/
│   ├── auth/                        # login + register screens, validation
│   ├── home/                        # pact list + check-in
│   ├── createpact/                  # new pact screen
│   ├── navigation/AppNavHost.kt
│   └── theme/
├── AppContainer.kt                  # simple manual dependency injection
├── HabitPactApp.kt
└── MainActivity.kt
```

## Run it
1. Start the backend ([habit-pact-backend](https://github.com/sanjay123-321/habit-pact-backend)) on port 8080.
2. Open this folder in Android Studio and let Gradle sync.
3. Run on an emulator. The app calls `http://10.0.2.2:8080/`, which is the emulator's address for
   your computer. For a real phone, change `BASE_URL` in `app/build.gradle.kts` to your computer's
   local IP and add that IP to `res/xml/network_security_config.xml`.
4. Register two accounts (for example on two emulators), create a pact from one with the other's
   username, and check in from both.

## Tests
```
./gradlew test
```

## API used
| Method | Path | Body |
|---|---|---|
| POST | `/auth/register` | `{ username, email, password }` |
| POST | `/auth/login` | `{ username, password }` |
| GET | `/pacts` | – (returns the signed-in user's pacts) |
| POST | `/pacts` | `{ partnerUsername, habitName }` |
| POST | `/pacts/{id}/checkin` | – |

## Related repo
- Spring Boot backend: [habit-pact-backend](https://github.com/sanjay123-321/habit-pact-backend)
