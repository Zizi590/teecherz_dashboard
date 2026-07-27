# Teecherz Tasks

A simple, offline-first To-Do app for Android, built with Kotlin and Jetpack Compose.

## Design overview

**Goal:** a fast, distraction-free task list you can use entirely offline — add
tasks, set a priority and optional due date, check them off, and filter the
list by status.

### Architecture

- **UI:** Jetpack Compose, Material 3 (with Material You dynamic color on
  Android 12+, falling back to a green-themed color scheme on older devices).
- **State:** MVVM — `TodoViewModel` exposes a `StateFlow<List<Task>>` derived
  from Room via Kotlin Flow, combined with the active filter.
- **Persistence:** Room (SQLite) — tasks are stored locally on the device, so
  the app works fully offline and survives restarts/reinstall-free updates.
- **Navigation:** a minimal two-screen state machine in `MainActivity`
  (list ↔ add/edit) — no navigation library needed for an app this size.

### Screens

1. **Task list** — top app bar, filter chips (All / Active / Completed), a
   scrollable list of task cards (checkbox, title, notes, priority + due-date
   chips, delete button), a "Clear completed" overflow action, and a floating
   action button to add a task. Shows a friendly empty state per filter.
2. **Add / edit task** — title, optional notes, a priority picker (Low /
   Medium / High), and an optional due date via the Material 3 date picker.

### Data model

```kotlin
data class Task(
    val id: Long = 0,
    val title: String,
    val notes: String = "",
    val dueDate: Long? = null,
    val priority: Priority, // LOW, MEDIUM, HIGH
    val isDone: Boolean = false,
    val createdAt: Long
)
```

Tasks are sorted: incomplete first, then by priority (High → Low), then by
due date (soonest first, undated last), then newest-created first.

## Project structure

```
app/src/main/java/com/teecherz/tasks/
├── MainActivity.kt                 # entry point, simple screen state machine
├── data/
│   ├── Task.kt                     # Room entity + Priority enum
│   ├── Converters.kt                # Room TypeConverter for Priority
│   ├── TaskDao.kt                   # queries
│   ├── TaskDatabase.kt              # Room database singleton
│   └── TaskRepository.kt            # thin repository over the DAO
├── ui/
│   ├── TodoViewModel.kt             # StateFlow-based view model + factory
│   ├── screens/
│   │   ├── TaskListScreen.kt
│   │   └── AddEditTaskScreen.kt
│   └── theme/                      # Color.kt, Type.kt, Theme.kt
```

## Building and installing

Requires JDK 17 and the Android SDK (easiest via Android Studio, which will
prompt to install anything missing).

1. Open the project root in Android Studio and let it sync.
2. Connect your Android device over USB with Developer Options + USB
   debugging enabled (or use an emulator), then click **Run**.

Or from the command line, with `ANDROID_SDK_ROOT` pointing at an installed
SDK (platform 34 + build-tools 34.0.0):

```bash
./gradlew assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Minimum supported Android version: **8.0 (API 26)**.
