# Reserve

Android app for managing lab and lecture hall reservations, built for the
**Lab & Lecture Hall Reservation System** assignment.

## Features

- Welcome, Login (validation, Forgot password, Remember Me) and Register screens
- Dashboard with a course filter and schedule cards
- Calendar month view with highlighted booking days
- History of past bookings
- Role-based permissions: lecturers can add / edit / delete schedules, students are read-only
- Local SQLite storage (`SQLiteOpenHelper`), Jetpack Compose + Material 3 UI

## Demo accounts

| User ID | Password | Role |
| --- | --- | --- |
| `STU001` | `1234` | Student (view only) |
| `LEC001` | `1234` | Lecturer (full manage) |

## Build

Open in Android Studio, or from the command line:

```
./gradlew :app:assembleDebug :app:testDebugUnitTest
```

The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk` and is also
attached to the v0.1.0 release.

## Presentation

A 6-slide presentation is included at
[presentation/Reserve-Presentation.pdf](presentation/Reserve-Presentation.pdf), built from real
device screenshots in [presentation/screenshots/](presentation/screenshots/).

## Documentation

See [DESIGN.md](DESIGN.md) for the UI, navigation flow, role permissions and SQLite schema.
