# Throat Care Manager

A local-first Android application for health management and patient care.

## Overview

Throat Care Manager is a native Android application designed for patients managing **specific health condition**. Built with a local-first architecture, the app ensures all health data remains on your device, providing maximum privacy and security for sensitive health information.

## Key Features

- **medication reminders and adherence tracking, symptom monitoring, medical report export**
- **Privacy-First Design** - 100% local data storage with no cloud synchronization
- **Offline Functionality** - Full app functionality without internet connection
- **Medical Data Export** - Generate local reports for healthcare provider consultations
- **Light Theme UI** - Calming, accessible interface designed for health applications

## Technical Architecture

### Platform & Technology
- **Platform**: Android native application
- **Language**: Kotlin
- **Min SDK**: API 24 (Android 7.0)
- **Target SDK**: API 34
- **Architecture**: MVVM with Clean Architecture principles
- **UI Framework**: Jetpack Compose / Material Design 3

### Data Storage
- **Local Database**: Room (SQLite wrapper)
- **Data Privacy**: All data stored locally on device
- **No Cloud Services**: Zero server dependencies
- **Backup/Restore**: Local file-based backup system

### Core Components
- **Medication Tracking**: Reminder system with adherence monitoring
- **Symptom Logging**: Daily symptom recording and trend analysis
- **Data Visualization**: Charts and graphs for health trend monitoring
- **Export Functionality**: PDF report generation for medical consultations

## Requirements

- Android Studio Hedgehog (2023.1.1) or later
- Kotlin 1.9.20 or higher
- Gradle 8.0 or higher
- Android SDK API 24+
- JDK 17

## Quick Start

### 1. Clone the Repository

```bash
git clone <repository-url>
cd Throat Care Manager
```

### 2. Open in Android Studio

1. Launch Android Studio
2. Select "Open an Existing Project"
3. Navigate to the project directory and open it
4. Wait for Gradle sync to complete

### 3. Configure Environment

Copy the example environment file:

```bash
cp .env.example .env
```

Edit .env with your configuration (if required).

### 4. Run the Application

Connect an Android device or start an emulator, then click the "Run" button in Android Studio.

## Project Structure

```
app/
├── src/main/
│   ├── java/com/<package>/
│   │   ├── ui/           # UI components and screens
│   │   ├── data/         # Data models and repositories
│   │   ├── domain/       # Business logic
│   │   └── utils/        # Utility functions
│   ├── res/              # Android resources
│   └── assets/           # Asset files
├── build.gradle.kts      # App-level build configuration
└── proguard-rules.pro    # ProGuard rules
```

## Privacy & Security

This application follows a **local-first** approach:

- All data stored locally on your device
- No account registration required
- No cloud synchronization
- No third-party analytics or tracking
- No advertising or monetization
- No internet connection required for core functionality

## Medical Disclaimer

This application is designed for health tracking and management purposes only. It does not provide medical advice, diagnosis, or treatment. Always consult with qualified healthcare professionals for medical decisions.

## Development Roadmap

- Enhanced data visualization features
- Improved export formats (CSV, Excel)
- Customizable reminder patterns
- Dark mode support
- Data analytics and insights

## Contributing

We welcome contributions! Please feel free to submit issues and pull requests.

### Development Guidelines

- Follow Kotlin coding conventions
- Write unit tests for new features
- Update documentation for API changes
- Ensure privacy-first design principles

## License

This project is licensed under the MIT License - see the LICENSE file for details.

## Support

For issues, questions, or suggestions:

- Submit an issue on GitHub
- Contact the development team

---

Built with love for patient health and privacy
