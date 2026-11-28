# Reserve - Lab & Lecture Hall Reservation System (Design Notes)

## UI implementation

The UI is built with Jetpack Compose (Material 3) and mirrors the three screens supplied
in the assignment PDF. Colors were sampled from those images:
teal `#377E7F`, dark background `#262626`, cards `#3D3D3D`, dropdown `#4C4C4C`.
The illustration on the Welcome screen is the actual image extracted from the PDF
(`res/drawable-nodpi/welcome_illustration.png`).

| Screen | File | Notes |
| --- | --- | --- |
| Welcome | `ui/WelcomeScreen.kt` | Title, PDF illustration, LOGIN / REGISTER buttons |
| Login | `ui/LoginScreen.kt` | User ID, Password, Sign In, Forgot password?, Remember Me |
| Register | `ui/RegisterScreen.kt` | Creates a new user in SQLite (Student / Lecturer) |
| Dashboard | `ui/DashboardScreen.kt` | Teal header, course filter, schedule cards, bottom nav |
| Reservation details | `ui/ReservationDetailScreen.kt` | Opened with the "Check" button |
| Schedule form | `ui/ScheduleFormScreen.kt` | Lecturer-only add / edit form |
| Calendar + History | `ui/CalendarHistorySections.kt` | Month grid and past bookings |

Icons are small hand-written vector drawables in `res/drawable`, so no icon library
dependency is required.

## Bottom navigation

| Tab | Content |
| --- | --- |
| Home | Schedule cards, filtered by the course dropdown |
| History | Past bookings only (date before today), newest first |
| Calendar | Month grid with prev/next arrows; days carrying a booking show a teal dot. Tapping a day lists that day's bookings. |
| Settings | Profile and Log out |

`data/ScheduleDates.kt` holds the date logic (`java.util.Calendar`, no `java.time` so it
also runs on minSdk 24 and in plain JVM tests): month-name to index mapping, `isPast`
and `isOn`.

## Role-based permissions

The role comes from `users.role` in SQLite and is read once at sign-in into
`MainActivity`'s `signedInUser`.

| Action | Student | Lecturer |
| --- | --- | --- |
| View schedules / details / calendar / history | yes | yes |
| `+ New Schedule` button on the dashboard | hidden | visible |
| Edit / Delete on the details screen | hidden | visible |

`canManage = signedInUser?.role == "Lecturer"` gates both the UI and the navigation
callbacks (`onAddSchedule`, `onEdit`) in `MainActivity`, so a student cannot reach the
schedule form. The form itself handles both create (`reservationId == null`) and edit.

## Navigation flow

```
Welcome ──LOGIN──> Login ──valid credentials──> Dashboard ──Check──> Reservation Details
   │                  │                            │                    │
   │                  │                            │          (lecturer)├──Edit──> Schedule Form
   │                  │                            │                    └──Delete (confirm)
   │                  │                            └──+ New Schedule──> Schedule Form
   └──REGISTER──> Register ──done──> Login        └── bottom tabs: Home / History / Calendar / Settings
                                                       └──Settings / Log out──> Welcome
```

Navigation is a simple `sealed interface Screen` state held in `MainActivity`, which
keeps the app dependency-free. Returning to the dashboard recreates it, so the schedule
list and course filter are re-read from SQLite after every add / edit / delete.

## Data (SQLite)

`data/AppDatabase.kt` uses `SQLiteOpenHelper` (no Room/Firebase), version 2. Database
`reservations.db` has two tables:

- `users(user_id, password, full_name, role)` - authentication and the profile shown in Settings.
- `reservations(id, course, month, day, year, start_time, end_time, hall, year_of_study, status)`.

Reads: `reservations(course)`, `reservation(id)`, `courses()`, `getUser(id)`,
`isValidLogin(...)`. Lecturer writes: `addReservation`, `updateReservation`,
`deleteReservation`.

Seed data includes older June 2024 bookings (so History is populated) and a few
Nov/Dec 2026 bookings (so the Calendar has highlighted days). Bumping the DB version
re-seeds on upgrade.

| User ID | Password | Role |
| --- | --- | --- |
| `STU001` | `1234` | Student (view only) |
| `LEC001` | `1234` | Lecturer (full manage) |

"Remember Me" stores the User ID in `SharedPreferences`.

## Validation and tests

`data/Validation.kt` holds pure input checks (no Android dependencies), including
`scheduleError` for the add/edit form. `data/ScheduleDates.kt` holds the date helpers.
Both are covered by `ValidationTest` (JUnit unit tests). Run them with the build:

```
./gradlew :app:assembleDebug :app:testDebugUnitTest
```

The debug APK is produced at `app/build/outputs/apk/debug/app-debug.apk`.
