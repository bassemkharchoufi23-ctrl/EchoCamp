# EcoCamp - AI Agent Instructions

This document provides essential guidelines for AI coding agents to be immediately productive in the EcoCamp Android codebase.

## 1. Project Overview

EcoCamp is an Android application for managing camping reservations, including user authentication, an admin panel, mapping features, face scanning for verification, and an AI assistant.

**Key Components & Architecture:**
- **User Management:** `LoginActivity`, `RegisterActivity`, `ProfileActivity` handle user authentication and profiles.
- **Admin Panel:** `AdminActivity`, `AdminReservationsActivity`, `DashboardAdminActivity` provide administrative functionalities.
- **Mapping:** `MapActivity` integrates OSMDroid for map functionalities.
- **Reservations:** `BookingActivity`, `ReservationFormActivity` manage the booking and reservation process.
- **Face Verification:** `FaceScanActivity` interacts with networking components (`okhttp`, `gson`, `org.json`) for face verification.
- **AI Assistant:** `AssistantActivity` is dedicated to an AI assistant feature.
- **Networking:** `okhttp`, `gson`, `org.json` are used for various API interactions, including face verification.
- **Image Loading:** Glide is used for efficient image loading.

## 2. Developer Workflows

### 2.1. Building the Project

This is a standard Gradle-based Android project.
- To build the project, use the Gradle wrapper:
  ```powershell
  .\gradlew build
  ```
- To run the application on a connected device or emulator:
  ```powershell
  .\gradlew installDebug
  ```

### 2.2. Running Tests

Unit and instrumentation tests are configured using JUnit and Espresso.
- To run all local unit tests:
  ```powershell
  .\gradlew testDebugUnitTest
  ```
- To run all connected Android instrumentation tests:
  ```powershell
  .\gradlew connectedDebugAndroidTest
  ```

### 2.3. Dependencies

Dependencies are managed in `app/build.gradle` and `gradle/libs.versions.toml`.
- **Note on OkHttp:** There are multiple `okhttp` versions declared in `app/build.gradle`. Ensure consistency by using a single version.

## 3. Project-Specific Conventions and Patterns

### 3.1. Permissions

The `app/src/main/AndroidManifest.xml` declares critical permissions:
- `android.permission.CAMERA`
- `android.permission.INTERNET`
- `android.permission.READ_MEDIA_IMAGES`
- `android.permission.READ_EXTERNAL_STORAGE`
When implementing features, ensure that necessary runtime permissions are requested and handled correctly according to Android best practices, especially for Camera and Storage access.

### 3.2. Navigation

Activities are defined in `app/src/main/AndroidManifest.xml`. Navigation between activities is handled using Android `Intent`s.

### 3.3. UI Components

The project uses `androidx.appcompat` and `com.google.android.material` for UI components. Follow Material Design guidelines.

## 4. Integration Points & External Dependencies

- **Firebase:** Indicated by `google-services.json` (not explicitly used in provided `build.gradle` but likely present for other services).
- **OSMDroid:** Integrated for mapping functionalities. Refer to OSMDroid documentation for map-related tasks.
- **Glide:** Used for image loading. Familiarity with Glide's API is crucial for image-heavy features.
- **REST APIs:** `okhttp`, `gson`, and `org.json` are used for consuming RESTful APIs, particularly for face verification. Pay attention to data models and API contracts.

## 5. File Structure Reference

- `app/build.gradle`: Module-level Gradle configuration and dependencies.
- `app/src/main/AndroidManifest.xml`: Application manifest, permissions, and activity declarations.
- `app/src/main/java/com/example/EcoCamp/`: Main source code directory.
- `app/src/main/res/`: Android resources (layouts, drawables, values, etc.).
- `gradle/libs.versions.toml`: Centralized dependency management.

## Feedback

Please provide feedback if any sections are unclear, incomplete, or if you discover new patterns that should be documented.
