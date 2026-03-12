# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Build Commands

```bash
# Build the project
./gradlew assembleDebug

# Build release APK
./gradlew assembleRelease

# Run unit tests
./gradlew test

# Run instrumented tests (requires connected device/emulator)
./gradlew connectedAndroidTest

# Clean build
./gradlew clean

# Lint check
./gradlew lint
```

## Project Architecture

This is an Android app that provides a ContentProvider mimicking Samsung's Reminder app database structure. It's designed to allow other apps to sync with Samsung Reminder data.

### Key Components

- **ReminderApplication**: Application singleton that holds `ReminderDBHelper` instance
- **ReminderDBHelper**: SQLite database with three tables:
  - `reminder`: Main reminder records (UUID, title, status, sync flags)
  - `alarm_event`: Alarm/scheduling data (linked via `reminder_uuid` foreign key)
  - `contents`: Checklist items and notes (linked via `reminder_uuid` foreign key)
- **ReminderProvider**: ContentProvider at authority `com.samsung.android.app.reminder` exposing paths:
  - `/open/reminder`, `/open/alarm_event`, `/open/contents` for data access
  - `/open/setting_info`, `/open/condition_preset` (not yet implemented)

### Tech Stack

- Kotlin with Jetpack Compose for UI
- Android Gradle Plugin 9.0.1, Kotlin 2.0.21
- minSdk 34, targetSdk 36
- Material 3 theming

### Database Schema Notes

The database mirrors Samsung Reminder's internal structure with sync flags for multiple backends:
- Gear (wearable) sync: `is_gear_synced`, `is_dirty_for_gear`, `is_deleted_for_gear`
- Cloud sync: `is_cloud_synced`, `is_dirty_for_cloud`, `is_deleted_for_cloud`
- Graph sync: `is_graph_synced`, `is_dirty_for_graph`, `is_deleted_for_graph`
