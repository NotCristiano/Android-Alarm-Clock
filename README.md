# Android Alarm Clock

A Kotlin alarm clock built with Jetpack Compose and Material 3. It stores alarms on the device with Room and uses Android's `AlarmManager` to schedule them.

## Features

- Create alarms, enable or disable them, and choose which weekdays they can fire on.
- Adjust alarm sound and vibration levels.
- Dismiss a triggered alarm from its dedicated screen.
- Keep alarm settings between app launches.

The scheduler selects the next matching time. After the alarm fires, toggle it off and on to schedule its next occurrence.

## Run on a device or emulator

You need Android Studio with support for Android Gradle Plugin 9.2, Android SDK 36.1 (API 36, minor version 1), and a Java 21 Gradle JVM. The app runs on Android 7.0 (API 24) and later.

1. Open the repository root in Android Studio and let Gradle sync.
2. Select the `app` run configuration and an emulator or connected Android device, then select **Run**.
3. Allow notifications when prompted. On Android 12 and later, if exact alarm access is unavailable, the app schedules an inexact alarm. To check triggering, create an alarm a few minutes ahead and lock the device.

To build and test from the command line:

```sh
./gradlew assembleDebug
./gradlew testDebugUnitTest
./gradlew connectedDebugAndroidTest
```

The last command needs an emulator or a connected device. On Windows, use `gradlew.bat`.

## Project layout

- [MainActivity.kt](app/src/main/java/pt/uevora/alarm/MainActivity.kt) and [ConfigAlarmScreen.kt](app/src/main/java/pt/uevora/alarm/ConfigAlarmScreen.kt) contain the Compose UI.
- [AlarmViewModel.kt](app/src/main/java/pt/uevora/alarm/AlarmViewModel.kt) manages alarm state and scheduling.
- [AlarmDatabase.kt](app/src/main/java/pt/uevora/alarm/AlarmDatabase.kt) defines local Room persistence.
- [AlarmReceiver.kt](app/src/main/java/pt/uevora/alarm/AlarmReceiver.kt) and [AlarmTriggerActivity.kt](app/src/main/java/pt/uevora/alarm/AlarmTriggerActivity.kt) handle alarm delivery and dismissal.
- [relatorio.txt](relatorio.txt) contains the original project notes in Portuguese.
