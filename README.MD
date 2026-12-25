# Water Hydration Android Widget

A native Android home-screen widget built using **Java and XML** that helps users track daily water intake, monitor hydration intervals, and maintain a consistent hydration routine.

The widget displays a hydration progress bar, water intake, activity timer, and a dynamic avatar that changes based on hydration status.

## Features

### 1. Water Intake Tracking
- Daily hydration goal: **2000 ml**
- Each water intake adds **250 ml**.
- Displays total water consumed in litres.
- Visual progress bar indicates daily hydration progress.
- Reset icon clears water intake and resets timers.

### 2. Dynamic Avatar
The avatar changes according to the time elapsed since the last drink.

| Stage | Condition | Display |
|---|---|---|
| Stage 3 | Less than 1 hour | Fresh / Active |
| Stage 2 | 1–2 hours | Tired |
| Stage 1 | 2 hours or more | Very tired |

- Clicking the Add Water button restores Stage 3.
- At night, Stage 3 is displayed with a "Good night" message.
- Portrait images use alpha masking to blend naturally into the widget background.

### 3. Hydration Schedule
- Water tracking is active from **6:00 AM to 6:00 PM**.
- Night mode runs from **6:00 PM to 6:00 AM**.
- Daily water intake resets at 6:00 AM.
- Water intake is restricted to one addition every 30 minutes.

### 4. Activity Stopwatch
- Starts at `00:00` after recording water intake.
- Displays elapsed time since the last drink.
- Updates periodically.
- Resets when another drink is recorded or the reset icon is clicked.

### 5. Cooldown Management
- Add Water button becomes disabled after recording 250 ml.
- Cooldown duration: 30 minutes.
- Disabled button uses a faded appearance.
- Button automatically becomes available when the cooldown expires.

### 6. Reset Functionality
The reset icon clears:
- Total water consumption.
- Progress bar.
- Cooldown timer.
- Activity stopwatch.
- Hydration stage timing.

## Technology Stack

| Technology | Version / Usage |
|---|---|
| Java | 21 |
| OpenJDK | 21.0.12.1+1 ARM64 |
| Android SDK | API 35 |
| Android Gradle Plugin | 8.7.3 |
| Gradle | 8.9 |
| XML | UI layouts and resources |
| Android App Widgets API | Home-screen integration |
| RemoteViews | Widget UI updates |
| AlarmManager | Scheduled updates |
| SharedPreferences | Local data persistence |
| Bitmap / Canvas | Image processing |
| LinearGradient | Alpha gradient generation |
| PorterDuff DST_IN | Avatar transparency masking |
| ADB | APK installation and debugging |

## Development Environment

- Operating System: Windows 11 ARM64
- Code Editor: Visual Studio Code
- Build Tool: Gradle
- Java Development Kit: OpenJDK 21
- Android Studio: Not required

## Project Configuration

| Property | Value |
|---|---|
| Project Name | MyAndroidWidget |
| Package Name | `com.example.widget` |
| Application ID | `com.example.widget` |
| Minimum SDK | API 23 |
| Compile SDK | API 35 |
| Target SDK | API 35 |
| Java Compatibility | Java 21 |

## Project Structure

```text
MyAndroidWidget/
│
├── app/
│   ├── src/
│   │   └── main/
│   │       ├── java/
│   │       │   └── com/example/widget/
│   │       │       ├── MyWidgetProvider.java
│   │       │       └── WaterWidgetProvider.java
│   │       │
│   │       ├── res/
│   │       │   ├── drawable/
│   │       │   │   ├── stage1.png
│   │       │   │   ├── stage2.png
│   │       │   │   ├── stage3.png
│   │       │   │   ├── widget_background.xml
│   │       │   │   ├── ic_reset.xml
│   │       │   │   ├── water_button_enabled.xml
│   │       │   │   └── water_button_disabled.xml
│   │       │   │
│   │       │   ├── layout/
│   │       │   │   └── water_widget_layout.xml
│   │       │   │
│   │       │   └── xml/
│   │       │       └── water_widget_info.xml
│   │       │
│   │       └── AndroidManifest.xml
│   │
│   └── build.gradle
│
├── build.gradle
├── settings.gradle
├── gradle/
└── gradlew.bat
```

*Note: The structure above highlights the primary files. Additional resources may exist in your project.*

## Build Instructions

### Prerequisites

Install and configure:

1. JDK 21
2. Android SDK
3. Gradle Wrapper
4. Android Platform Tools (ADB)

### Step 1: Clone the repository

```bash
git clone <YOUR_REPOSITORY_URL>
cd MyAndroidWidget
```

### Step 2: Build the APK

On Windows PowerShell:

```powershell
.\gradlew.bat assembleDebug
```

### Step 3: Locate the APK

```text
app/build/outputs/apk/debug/app-debug.apk
```

### Step 4: Install using ADB

```powershell
& "C:\Android\Sdk\platform-tools\adb.exe" install -r "app\build\outputs\apk\debug\app-debug.apk"
```

### Step 5: Add the widget

1. Install the application.
2. Long-press the Android home screen.
3. Open the Widgets section.
4. Find the hydration widget.
5. Drag the widget onto the home screen.

## Widget Design

- Widget layout: Medium (4 × 2 grid).
- Left section: Avatar (30%).
- Right section: Hydration tracker (70%).
- Background: `#101827`.
- Progress indicator: `#38BDF8`.
- Water intake increment: 250 ml.
- Daily target: 2000 ml.

## Data Storage

The widget uses Android `SharedPreferences` for local persistence.

Stored information includes:

- Daily water consumption.
- Last drink timestamp.
- Next permitted drink timestamp.
- Activity stopwatch start time.
- Hydration day start timestamp.

No backend server or external database is required.

## Future Enhancements

- Weekly and monthly hydration statistics.
- Customizable daily hydration goals.
- Configurable water intake intervals.
- Notification reminders.
- Historical water consumption tracking.
- Multiple widget sizes and themes.
- Hydration analytics and charts.

## License

This project is currently intended for personal use and experimentation. Add an appropriate open-source license before distributing or publishing it publicly.