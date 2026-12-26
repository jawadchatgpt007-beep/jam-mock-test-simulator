# JAM Mock Test Simulator

A TCS iON–styled Computer-Based Test (CBT) simulator for **IIT JAM**, **GATE**, **CSIR NET**, **CUET PG**, and more. Upload any question paper PDF and an optional answer key (PDF or JSON) — everything stays private and works offline on your device.

## Download App

| Platform | Download / Install | Notes |
| --- | --- | --- |
| **Android (APK)** | [**Download JAM-Mock-Test-Simulator-v1.0.0.apk**](https://github.com/jawadchatgpt007-beep/jam-mock-test-simulator/releases/latest/download/JAM-Mock-Test-Simulator-v1.0.0.apk) | Direct signed APK (~715 KB), 100% offline from first launch (includes PDF.js & jsPDF) |
| **iPhone / iPad (iOS / iPadOS)** | [**Open Web App to Install**](https://jawadchatgpt007-beep.github.io/jam-mock-test-simulator/) | Open in **Safari → Share → Add to Home Screen → Add** for a full-screen offline app |
| **All Releases** | [**GitHub Releases**](https://github.com/jawadchatgpt007-beep/jam-mock-test-simulator/releases/latest) | Includes Android APK and offline web bundle (`.zip`) |

### Android APK Install Steps
1. Tap [**Download JAM-Mock-Test-Simulator-v1.0.0.apk**](https://github.com/jawadchatgpt007-beep/jam-mock-test-simulator/releases/latest/download/JAM-Mock-Test-Simulator-v1.0.0.apk).
2. Open the downloaded `.apk` file (if prompted, allow **Install from this source** / **Unknown apps** for your browser).
3. Tap **Install**, then launch **JAM Mock** from your app drawer.
4. Supports PDF/JSON file picker, **Export JSON**, **Download Result PDF** (saves to `Downloads/JAM Mock/`), and automatic saving of your last 10 tests offline.

### Android PWA Alternative (No APK Prompt)
1. Open **https://jawadchatgpt007-beep.github.io/jam-mock-test-simulator/** in **Chrome** (or Edge).
2. Tap **Install App** in the header (or **⋮ Menu → Install app / Add to Home screen**).

### iPhone / iPad Install Steps
1. Open **https://jawadchatgpt007-beep.github.io/jam-mock-test-simulator/** in **Safari**.
2. Tap the **Share** button (square with an arrow pointing up).
3. Scroll down and tap **Add to Home Screen** → **Add**.
4. Launch **JAM Mock** from your Home Screen icon for a full-screen, no-browser-bar app experience that works offline.

> **Why is there no direct `.ipa` file for iPhone/iPad?** Apple does not allow direct `.ipa` app downloads from GitHub without a paid Apple Developer signature. Installing via Safari **Add to Home Screen** gives you a permanent, full-screen standalone app with offline support and local storage that never expires.

## Features

- **Automatic Last 10 Tests History (Full Details)**
  - Automatically saves your **last 10 completed tests** locally (`localStorage` + `IndexedDB`).
  - Stores **Which exam** (e.g., `IIT JAM`, `GATE`, `CSIR NET`, `CUET PG`, or custom), **Exam name / Paper title**, **Date & time**, **Candidate name**, **Full marks** (`score / max`, percentage, accuracy, positive marks gained, negative marks deducted, correct, wrong, unattempted, time used, warnings).
  - Stores **section-wise breakdown** and **every question's full response data** (status, your answer, correct answer, result, marks, time spent, and answer key snapshot).
  - Also caches the **question paper PDF** per test in IndexedDB (automatically pruned to the last 10 tests + current paper) so clicking any past test lets you tap any question row to view the original question and highlighted options.
  - **Tap any test card** on either the Setup screen or Result screen to open its complete previous report.
  - Includes **Edit exam details**, **Retake this paper**, **Copy responses JSON**, **Download result PDF**, **Export JSON** (backup all saved history), and individual **Delete (`×`)**.
- **TCS iON Exam Interface**
  - Sharp PDF rendering per question with pinch/scroll zoom, section tabs, question palette, timer, mark for review, virtual numeric keypad (NAT), scientific calculator, and anti-back/fullscreen warnings.
- **Privacy & Offline First**
  - Your PDFs, answer keys, and last 10 test results never leave your device.
  - Both the Android APK and the installed PWA work offline.

## Rebuild Android APK from Source

Requires Android SDK (API 35 & build-tools 35.0.0) and JDK 11+:

```bash
./android/build.sh
```

Output is written to `android/build/JAM-Mock-Test-Simulator-v1.0.0.apk` (a signing keystore is generated locally at `~/.jammock-release.keystore` if not present).

## Local Web Usage

Serve the folder over HTTP (required for Service Worker & PWA features):

```bash
python3 -m http.server 8000
```

Then open `http://localhost:8000`.
