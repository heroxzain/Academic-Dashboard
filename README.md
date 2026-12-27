# Academic Dashboard

A simple Android application featuring home-screen widget for checking your weekly class schedule, name of classes and their times, faculty details, and room/venues at a glance. 

**[Download Latest APK](https://github.com/heroxzain/AcademicDashboard/releases/latest)**

---

## Screenshots

| Main Dashboard | Home-Screen Widget |
| :---: | :---: |
| ![Main Dashboard](screenshots/Dashboard.jpeg) | ![Home-Screen Widget](screenshots/Widget.jpeg) |

---

## Installation

### Option A: Install APK (Android Users)
1. Download the `.apk` file from the [Releases](https://github.com/heroxzain/AcademicDashboard/releases/latest) page on your Android phone.
2. Open the downloaded file and allow **Install unknown apps** for your browser or file manager if prompted.
3. Tap **Install** and launch **Academic Dashboard**.

### Option B: Build from Source (Windows/Linux)
Prerequisites: **Android Studio** (with Android SDK installed) and **Git**.

1. Clone the repository:
   ```bash
   git clone https://github.com/heroxzain/AcademicDashboard.git
   cd AcademicDashboard
   ```
2. Open the AcademicDashboard folder in Android Studio.
3. Wait for Gradle Sync to finish.
4. To get the application running, either: 
   * Run on an Emulator in Android Studio.
   * Run on Physical Android device (with USB Debugging enabled).
   * Build an APK from the terminal:
        * Linux / macOS: ```./gradlew assembleDebug```
        * Windows (PowerShell / CMD): ```.\gradlew.bat assembleDebug```
    * The built APK is generated under app/build/outputs/apk/debug/.

--- 

## Usage
1. Open Academic Dashboard once after installing to view your subjects, instructors, credit hours, and daily schedule.
2. Long-press an empty space on your Android home screen and tap Widgets.
3. Find Academic Dashboard and drag the widget onto your home screen.
4. Resize or position it as preferred for quick between-class schedule checks without opening the full app.
---
## Project Structure
```
AcademicDashboard/
├── app/                   # Android application module (source, layouts, widget, resources)
├── gradle/                # Gradle Wrapper JAR & configuration
├── build.gradle.kts       # Top-level Gradle build config (Kotlin DSL)
├── settings.gradle.kts    # Project settings & module declarations
├── gradle.properties      # Shared JVM & Gradle flags
├── gradlew                # Gradle Wrapper script for Linux / macOS
└── gradlew.bat            # Gradle Wrapper script for Windows
```
---
## Roadmap
* **Independent refactor:** Rebuild and deepen the architecture manually as we expand our core native Android skills (Kotlin, XML, Gradle, and widget lifecycles).
* **Multi-semester support:** Editable schedules and profiles ready for any semester.
* **Academic utilities:** Next-class countdowns, assignment/quiz reminders, and theme customization.
* **Automated releases:** GitHub Actions workflow to build and attach APKs on tagged releases.
---

## Authors
* Muhammad Zain Alvi
* Muhammad Hassan Khawaja

---
