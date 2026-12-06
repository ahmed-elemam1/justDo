# justDo

A calm, friendly to-do app for Android: plan your day, group work into projects and get a nudge before things are due.

justDo is a personal portfolio project, built to show how I structure a production Android app: a multi-module Clean Architecture codebase, a custom Compose design system, and the details that make an app feel finished (7 languages with right-to-left Arabic, dark mode, real notifications, empty states and edge cases).

## Features

- **Today at a glance:** a time-based greeting, today's progress and the tasks that need you next.
- **Tasks:** a due date and time, a reminder, a status (to do, in progress, done) and one of 8 categories, each with its own colour and icon.
- **Projects:** 12 icons and 6 colours, start and end dates, and progress across their tasks.
- **Calendar:** a strip with every day of the month, a month and year picker, and dots on days that have tasks.
- **Search:** across tasks and projects, with recent searches.
- **Notifications:**
  - Reminders with **Done**, **Snooze 15 min** and **Tomorrow** buttons, and an Undo step after Done.
  - Several reminders at once are grouped into one.
  - A morning summary of the day.
  - An in-app screen for overdue tasks and what's coming up.
- **Make it yours:** a profile photo or one of 16 illustrated avatars, your name, which day the week starts on, and light or dark theme.
- **7 languages:** English, العربية (right-to-left), Français, Deutsch, Español, Русский and Українська. The language can be changed per app, and digits are Western everywhere.

## Tech stack

| Area | Choice |
| --- | --- |
| Language | Kotlin, Coroutines & Flow |
| UI | Jetpack Compose, Material 3 underneath a custom design system (tokens, components, icons) |
| Architecture | Clean Architecture: UI → ViewModel (MVVM, `StateFlow`) → use cases → repositories |
| Navigation | Navigation 3 with a back stack per tab |
| DI | Hilt |
| Storage | Room (tasks and projects), DataStore (preferences and profile) |
| Background work | WorkManager (reminders and the morning summary) |
| Build | Gradle convention plugins (`build-logic`), version catalog, Compose compiler stability config |
| Tests | JUnit with hand-written fakes (`core:testing`), run on every push by GitHub Actions |

## Architecture

Every feature is its own module and depends only on `core` modules, never on another feature. The `app` module wires everything together: navigation, the dock and Hilt.

```mermaid
graph TD
    app --> features["feature:* (home, calendar, projects, addtask, …)"]
    app --> navigation["core:navigation"]
    app --> notifications["core:notifications"]
    features --> ui["core:ui"]
    features --> domain["core:domain"]
    ui --> designsystem["core:designsystem"]
    notifications --> domain
    notifications --> ui
    data["core:data"] --> domain
    data --> database["core:database"]
    data --> datastore["core:datastore"]
    domain --> model["core:model"]
    app --> data
```

- **`core:model`** holds plain Kotlin data classes with no Android code.
- **`core:domain`** holds use cases and repository interfaces as a pure JVM module, so it is fast to test.
- **`core:data`** implements the repositories with Room and DataStore.
- **`core:designsystem`** holds colour and type tokens, components and icons, 1:1 with the design files.
- **`core:ui`** holds UI pieces shared by features (avatars, pickers, formatting).
- **`core:notifications`** builds the notifications and schedules them with WorkManager.

## Building

You need a recent Android Studio and JDK 17 or newer. The app runs on Android 8.0 (API 26) and up.

```bash
./gradlew assembleDebug        # build the debug APK
./gradlew testDebugUnitTest    # unit tests (plus :core:model:test and :core:domain:test for the JVM modules)
```

## License

© 2026 Ahmed Elemam. All rights reserved.

The source is public so you can read it and see how the app is built. Please don't copy, redistribute or publish it, or apps built from it, without my permission.
