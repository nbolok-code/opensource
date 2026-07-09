# 🏃 FIT-TRACK - Smart Fitness & Health Tracking Application

![Android](https://img.shields.io/badge/Android-3DDC84?style=for-the-badge&logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)
![SQLite](https://img.shields.io/badge/SQLite-07405E?style=for-the-badge&logo=sqlite&logoColor=white)
![GitHub](https://img.shields.io/badge/GitHub-100000?style=for-the-badge&logo=github&logoColor=white)

---

<!-- TABLE OF CONTENTS -->
<details>
  <summary>📑 Table of Contents</summary>
  <ol>
    <li><a href="#-project-overview">Project Overview</a></li>
    <li><a href="#-screenshots">Screenshots</a></li>
    <li><a href="#-core-features">Core Features</a></li>
    <li><a href="#%EF%B8%8F-technical-architecture">Technical Architecture</a></li>
    <li><a href="#-build--run">Build & Run</a></li>
    <li><a href="#-contributors">Contributors</a></li>
    <li><a href="#-license">License</a></li>
  </ol>
</details>

---

## 📱 **Project Overview**

**FIT-TRACK** is a comprehensive **smart fitness and health tracking Android application** designed to help users monitor, analyze, and improve their physical wellness. Built with **Kotlin** and **Jetpack Compose**, the application provides an all-in-one solution for fitness enthusiasts to track workouts, monitor health metrics, set goals, and visualize progress through an intuitive and engaging interface.

> ### 🎯 **Mission**
> *"Empowering individuals to achieve their fitness goals through intelligent tracking, personalized insights, and seamless user experience."*

---

## 📸 **Screenshots**

<div align="center">
  <img src="https://github.com/user-attachments/assets/a9595caa-4289-4943-846e-55544abe5b79" width="180" />
  <img src="https://github.com/user-attachments/assets/ebfa0884-712a-4df1-80dd-3f84ae6bace8" width="180" />
  <img src="https://github.com/user-attachments/assets/823ad6e4-e55e-48d9-89b2-b239b3062a34" width="180" />
  <img src="https://github.com/user-attachments/assets/830de889-6408-4ee6-9118-d19a87fe1f83" width="180" />
  <br/>
  <img src="https://github.com/user-attachments/assets/3d42ee8e-968a-4551-83b7-254184f974c7" width="180" />
  <img src="https://github.com/user-attachments/assets/c388b3c0-dd73-4430-8c3a-107882a777b6" width="180" />
  <img src="https://github.com/user-attachments/assets/a897a019-9517-4f3e-85b1-b55d671e1c37" width="180" />
  <img src="https://github.com/user-attachments/assets/dd5ff64e-365c-43b3-b39d-6ac92b0a8f01" width="180" />
</div>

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


- **`data/local`** — Room entities, DAOs, type converters, and the `FitTrackDatabase`.
- **`data/prefs`** — `SessionManager` (DataStore) for the logged-in user and dark-mode preference.
- **`data/repository`** — `FitTrackRepository`, the single source of truth for all features.
- **`domain`** — pure, unit-tested helpers (`HealthCalculators`: BMI, calories, hydration).
- **`ui/<feature>`** — one ViewModel + screen per feature, wired through `appViewModel { }`.

---

## 🚀 **Build & Run**

```bash
# Build the debug APK
./gradlew assembleDebug

# Run unit tests
./gradlew testDebugUnitTest

## 👥 **Contributors**

| Name | Role | GitHub |
|------|------|--------|
| **Nathan Bolokonya** | Lead Developer | [@nbolok-code](https://github.com/nbolok-code) |
| **Shalom** | UI/UX Designer | [@shalom](https://github.com/shalom) |
| **Chimwemwe** | Database Developer | [@chimwemwe](https://github.com/chimwemwe) |
| **Ellanive** | Features Developer | [@ellanive](https://github.com/ellanive) |
| **Temwa** | Features Developer | [@temwa](https://github.com/temwa) |

---

## 📊 **Contributions Overview**

| Name | Role | Contributions |
|------|------|---------------|
| **Nathan Bolokonya** | Lead Developer | Authentication, Dashboard, Navigation, Theme, Main Activity |
| **Shalom** | UI/UX Designer | Profile Screen, Settings Screen, Goals Screen |
| **Chimwemwe** | Database Developer | Room Database, DAOs, Repository Pattern, Reminders |
| **Ellanive** | Features Developer | Step Counter, Calorie Tracker, Water Intake, Sensor Integration |
| **Temwa** | Features Developer | Workouts Screen, BMI Calculator, Progress Analytics, Utility Classes |

---

## 👨‍💻 **Meet the Team**

### Nathan Bolokonya — *Lead Developer*
- Project architecture design
- Authentication system (Login, Register, Landing)
- Dashboard UI and ViewModel
- Navigation setup
- App theme and components
- MainActivity & FitTrackApp

### Shalom — *UI/UX Designer*
- Profile Screen
- Settings Screen
- Goals Screen
- UI consistency and user experience

### Chimwemwe — *Database Developer*
- Room Database setup
- DAO implementation
- Repository pattern
- Reminders Screen
- Data persistence

### Ellanive — *Features Developer*
- Step Counter with real-time tracking
- Calorie Tracker
- Water Intake monitoring
- Sensor integration
- Fitness data collection

### Temwa — *Features Developer*
- Workouts Screen
- BMI Calculator
- Progress Analytics
- Utility classes
- Health calculations

---

## 👥 **Team Contributions**

| Feature | Contributor |
|---------|-------------|
| Authentication System | Nathan Bolokonya |
| Dashboard UI | Nathan Bolokonya |
| Navigation | Nathan Bolokonya |
| Theme & Components | Nathan Bolokonya |
| Profile Screen | Shalom |
| Settings Screen | Shalom |
| Goals Screen | Shalom |
| Database Setup | Chimwemwe |
| Repository Pattern | Chimwemwe |
| Reminders | Chimwemwe |
| Step Counter | Ellanive |
| Calorie Tracker | Ellanive |
| Water Intake | Ellanive |
| Sensor Integration | Ellanive |
| Workouts Screen | Temwa |
| BMI Calculator | Temwa |
| Progress Analytics | Temwa |
| Utility Classes | Temwa |

---

## 📝 **How to Contribute**

1. Fork the repository
2. Create a feature branch: `git checkout -b feature/your-feature`
3. Commit your changes: `git commit -m "feat: add your feature"`
4. Push to the branch: `git push origin feature/your-feature`
5. Open a Pull Request

---

## 📋 **Pull Request History**

| PR # | Branch | Title | Merged |
|------|--------|-------|--------|
| #1 | feature/auth-system | Authentication and Dashboard | ✅ |
| #2 | feature/profile | Profile, Settings, Goals | ✅ |
| #3 | feature/database | Database and Reminders | ✅ |
| #4 | feature/fitness | Fitness Features | ✅ |
| #5 | feature/workouts | Workout Features | ✅ |

---

<p align="center">
  <i>Built with ❤️ by the FIT-TRACK Team</i>
</p>
