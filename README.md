# mobile-qa-sandbox

A hands-on Android app built for learning and practicing mobile UI test automation. Covers real-world scenarios including tap & hold with progress feedback, swipe gestures, runtime permissions, photo capture, gallery picker, push notifications, and contact search — all in one place.

[![Download APK](https://img.shields.io/github/v/release/sharisroy/mobile-qa-sandbox?label=Download%20APK&logo=android&color=4CAF50)](https://github.com/sharisroy/mobile-qa-sandbox/releases/latest)

---

## Table of Contents

- [Purpose](#purpose)
- [How to Use This App](#how-to-use-this-app)
- [Screens & Features](#screens--features)
- [Getting Started](#getting-started)
- [Download Latest APK](#download-latest-apk)
- [Install the APK](#install-the-apk)
- [Build Your Own APK](#build-your-own-apk)
- [Project Structure](#project-structure)
- [Tech Stack](#tech-stack)
- [Automation Notes](#automation-notes)
- [Permissions Used](#permissions-used)
- [License](#license)

---

## Purpose

This app is designed as a **practice target** for mobile QA engineers learning tools like Appium, Espresso, or UI Automator. Every screen and interaction is intentionally built to represent common automation challenges found in real production apps.

---

## How to Use This App

### 1. First-time setup
- Open the app — you land on the **Home / Login** screen
- Tap **Create Account** to register a new user
- Fill in all required fields and tap **Register**
- You will be taken back to the login screen

### 2. Login
- Enter the email and password you registered with
- Tap **Login** — you will be taken to the **Profile** screen
- From the Profile screen you can **Update Profile** or **Change Password**

### 3. Explore the Features playground
- On the Home screen tap **Explore Features** (no login required)
- You will land on the **Features** screen with the following interactions:

| Step | What to do | Expected result |
|---|---|---|
| Tap & Hold | Press and hold the round button | Orange progress ring fills; dialog appears at 100% |
| Swipe Right | Drag the arrow icon from left to right | Arrow slides across; success message at the end |
| Contacts Permission | Tap the button | System permission dialog appears |
| Contact Search | After granting contacts, type in the search box | List filters in real time |
| Camera | Tap the camera button | Permission dialog, then camera opens |
| Gallery | Tap the gallery button | Image picker opens; selected image previewed |
| Notification Permission | Tap the button | System permission dialog (Android 13+) |
| Send Notification | Tap the button | Push notification appears in the status bar |

### 4. Logout
- On the Profile screen tap the menu icon → **Logout** to return to the Home screen

> **Note:** All data is stored in memory only. It resets when the app is closed.

---

## Screens & Features

### Home Screen
- Email and password login form with inline validation
- Navigate to Create Account
- Navigate to the Features playground (no login required)

### Registration Screen
- Full registration form: name, email, password, gender, date of birth, marital status, address, country, mobile number
- Terms & Conditions checkbox
- Form validation with error messages

### Profile Screen
- Displays all saved profile information
- Access to Update Profile and Change Password

### Update Profile Screen
- Edit all profile fields
- Save changes with validation

### Change Password Screen
- Current password verification
- New password with confirmation match

### Features Playground
Purpose-built screen for automation practice:

| Feature | What it tests |
|---|---|
| **Tap & Hold button** | Long press gesture — circular progress ring fills over 2 seconds; dialog appears at 100% |
| **Swipe Right** | Swipe gesture — arrow icon travels left to right; success message fires when it reaches the end |
| **Request Contacts Permission** | Runtime permission dialog (`READ_CONTACTS`) |
| **Contact Search** | Search field filters a live contacts list after permission is granted |
| **Request Camera & Take Photo** | Runtime permission dialog (`CAMERA`) then launches camera intent |
| **Pick from Gallery** | Opens system image picker; selected image previewed in-app |
| **Request Notification Permission** | Runtime permission dialog (`POST_NOTIFICATIONS`, Android 13+) |
| **Send Push Notification** | Triggers a local system notification |

---

## Getting Started

### Prerequisites
- Android Studio Hedgehog or newer
- JDK 11 or newer
- Android device or emulator running **Android 12+ (API 31+)**
- USB debugging enabled on your device (if using a physical device)

### Clone the repository

```bash
git clone https://github.com/sharisroy/mobile-qa-sandbox.git
cd mobile-qa-sandbox
```

### Open in Android Studio
1. Open **Android Studio**
2. Select **File → Open** and choose the `mobile-qa-sandbox` folder
3. Wait for Gradle sync to complete
4. Select your device or emulator from the toolbar
5. Click **Run ▶** or press `Shift + F10`

### Run on a physical device
1. Enable **Developer Options** on your Android device
   - Go to **Settings → About phone** → tap **Build number** 7 times
2. Enable **USB Debugging** under **Settings → Developer Options**
3. Connect your device via USB
4. Select the device in Android Studio and click **Run ▶**

---

## Download Latest APK

> **Quickest way to get the app running on your device — no build tools needed.**

[**Download latest APK →**](https://github.com/sharisroy/mobile-qa-sandbox/releases/latest)

Or go to the [Releases page](https://github.com/sharisroy/mobile-qa-sandbox/releases) to browse all versions and download a specific release.

---

## Install the APK

If you just want to install the app without building from source:

### Option 1 — Download from GitHub Releases (recommended)
1. Open the [latest release](https://github.com/sharisroy/mobile-qa-sandbox/releases/latest) on your Android device browser
2. Tap the `app-debug.apk` file to download it
3. Once downloaded, tap the notification to install
4. If prompted, go to **Settings → Install unknown apps** and allow your browser or file manager
5. Tap **Install**

### Option 2 — Install via ADB
```bash
adb install app-debug.apk
```

### Option 3 — Build from source
```
app/build/outputs/apk/debug/app-debug.apk
```
See [Build Your Own APK](#build-your-own-apk) below.

> **Note:** When uploading a new release to GitHub, attach the APK file from  
> `app/build/outputs/apk/debug/app-debug.apk` to the release assets.

---

## Build Your Own APK

### Debug APK (for testing)
```bash
./gradlew assembleDebug
```
Output: `app/build/outputs/apk/debug/app-debug.apk`

### Release APK (signed)
```bash
./gradlew assembleRelease
```
Output: `app/build/outputs/apk/release/app-release-unsigned.apk`

> **Note:** Release builds require a signing keystore. See the [Android signing docs](https://developer.android.com/studio/publish/app-signing) for setup instructions.

---

## Project Structure

```
mobile-qa-sandbox/
├── app/
│   ├── src/main/
│   │   ├── java/com/haris/testapp/
│   │   │   ├── HomeActivity.java           # Login screen (launcher)
│   │   │   ├── RegistrationActivity.java   # Create account
│   │   │   ├── ProfileActivity.java        # View profile
│   │   │   ├── UpdateProfileActivity.java  # Edit profile
│   │   │   ├── ChangePasswordActivity.java # Change password
│   │   │   ├── FeaturesActivity.java       # Automation playground
│   │   │   └── ProfileDataStore.java       # In-memory data store
│   │   └── res/
│   │       ├── layout/                     # XML layouts for each screen
│   │       ├── drawable/                   # Vector icons
│   │       └── values/                     # Colors, strings, themes
│   └── build.gradle.kts
├── .gitignore
├── README.md
├── build.gradle.kts
└── settings.gradle.kts
```

---

## Tech Stack

| Item | Detail |
|---|---|
| Language | Java |
| Min SDK | 31 (Android 12) |
| Target SDK | 35 (Android 15) |
| UI | Material Components 3 |
| Architecture | Single-activity pattern per screen |
| Data storage | In-memory (`ProfileDataStore`) |
| Build system | Gradle with Kotlin DSL |

---

## Automation Notes

- The app uses a **fixed light theme** — it does not respond to system dark/light mode, so UI element colors are consistent across test environments
- All interactive elements have `contentDescription` set for Appium/UI Automator locator support
- The **Features screen is accessible without login**, making it easy to navigate to directly in test scripts
- Runtime permission dialogs are triggered on demand — tests can grant or deny them individually
- Data resets on every app restart — no cleanup steps needed between test runs

---

## Permissions Used

| Permission | When requested |
|---|---|
| `READ_CONTACTS` | Contacts permission button on Features screen |
| `CAMERA` | Camera button on Features screen |
| `READ_EXTERNAL_STORAGE` | Gallery button (Android 12 and below only) |
| `POST_NOTIFICATIONS` | Notification permission button (Android 13+) |

---

## License

This project is open source and available for personal learning and QA practice purposes.
