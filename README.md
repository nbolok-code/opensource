# 🏃 FIT-TRACK - Smart Fitness & Health Tracking Application

![Android](https://img.shields.io/badge/Android-3DDC84?style=for-the-badge&logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)
![SQLite](https://img.shields.io/badge/SQLite-07405E?style=for-the-badge&logo=sqlite&logoColor=white)
![GitHub](https://img.shields.io/badge/GitHub-100000?style=for-the-badge&logo=github&logoColor=white)

---

## 📱 **Project Overview**

**FIT-TRACK** is a comprehensive **smart fitness and health tracking Android application** designed to help users monitor, analyze, and improve their physical wellness. Built with **Kotlin** and **Jetpack Compose**, the application provides an all-in-one solution for fitness enthusiasts to track workouts, monitor health metrics, set goals, and visualize progress through an intuitive and engaging interface.

> ### 🎯 **Mission**
> *"Empowering individuals to achieve their fitness goals through intelligent tracking, personalized insights, and seamless user experience."*

---

## ✨ **Core Features**

| # | Feature | Description |
|---|---------|-------------|
| 🔐 | **User Authentication** | Secure Sign Up, Login, and Logout functionality with session management |
| 👤 | **User Profile** | Store and manage personal information (Name, Age, Gender, Height, Weight) |
| 🏃 | **Workout Tracking** | Record walking, running, cycling, and gym workouts with duration and distance |
| 👣 | **Step Counter** | Real-time step counting with daily goals and progress tracking |
| 🔥 | **Calorie Tracker** | Estimate calories burned during exercise and record calories consumed |
| ⚖️ | **BMI Calculator** | Calculate Body Mass Index with category display and health recommendations |
| 💧 | **Water Intake** | Log daily water consumption with customizable hydration goals |
| 🎯 | **Goals Setting** | Set daily/weekly fitness targets with real-time progress tracking |
| 📈 | **Progress Dashboard** | Visual workout history, trends, and statistics with charts |
| 🔔 | **Smart Reminders** | Exercise, water, meal, and medication reminders with notifications |
| 🌙 | **Dark Mode** | Toggle between light and dark themes for comfortable viewing |
| 📅 | **Workout History** | Comprehensive workout archives with date-based filtering |

---

## 🏗️ **Technical Architecture**

### **Development Stack**

| Component | Technology |
|-----------|------------|
| **IDE** | Android Studio Giraffe+ |
| **Language** | Kotlin |
| **Minimum SDK** | API 24 (Android 7.0) |
| **Compile / Target SDK** | API 36 |
| **Database** | Room Database (SQLite) |
| **UI Framework** | Jetpack Compose (Material 3) |
| **Navigation** | Navigation Compose |
| **State / Session** | ViewModel + Kotlin Flow + DataStore |
| **Charts** | Custom Compose canvas charts |
| **Sensors** | Android Sensor Framework (Step Counter) |
| **Notifications** | AlarmManager + Notification API |

### **Architecture Pattern**

The app follows a layered MVVM architecture:

```
UI (Composables) → ViewModel (StateFlow) → Repository → Room DAOs / DataStore
```

- **`data/local`** — Room entities, DAOs, type converters, and the `FitTrackDatabase`.
- **`data/prefs`** — `SessionManager` (DataStore) for the logged-in user and dark-mode preference.
- **`data/repository`** — `FitTrackRepository`, the single source of truth for all features.
- **`domain`** — pure, unit-tested helpers (`HealthCalculators`: BMI, calories, hydration).
- **`ui/<feature>`** — one ViewModel + screen per feature, wired through `appViewModel { }`.

## 🚀 **Build & Run**

```bash
# Build the debug APK
./gradlew assembleDebug

# Run unit tests
./gradlew testDebugUnitTest
```

Open the project in Android Studio and run the `app` configuration on an emulator or device (API 24+).
