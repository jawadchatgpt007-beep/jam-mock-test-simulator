# JAM Mock Test Simulator

A TCS iON–styled Computer-Based Test (CBT) simulator for **IIT JAM**, **GATE**, **CSIR NET**, **CUET PG**, and more. Upload any question paper PDF and an optional answer key (PDF or JSON) — everything stays private and works offline on your device.

## Download App

| Platform | Download / Install | Notes |
| --- | --- | --- |
| **Android (APK)** | [**Download JAM-Mock-Test-Simulator-v1.2.1.apk**](https://github.com/jawadchatgpt007-beep/jam-mock-test-simulator/releases/latest/download/JAM-Mock-Test-Simulator-v1.2.1.apk) | Direct signed APK (~719 KB), true immersive fullscreen, 100% offline from first launch |
| **iPhone / iPad (iOS / iPadOS)** | [**Open Web App to Install**](https://jawadchatgpt007-beep.github.io/jam-mock-test-simulator/) | Open in **Safari → Share → Add to Home Screen → Add** for a full-screen offline app |
| **All Releases** | [**GitHub Releases**](https://github.com/jawadchatgpt007-beep/jam-mock-test-simulator/releases/latest) | Includes Android APK and offline web bundle (`.zip`) |

### Android APK Install Steps
1. Tap [**Download JAM-Mock-Test-Simulator-v1.2.1.apk**](https://github.com/jawadchatgpt007-beep/jam-mock-test-simulator/releases/latest/download/JAM-Mock-Test-Simulator-v1.2.1.apk).
2. Open the downloaded `.apk` file (if prompted, allow **Install from this source** / **Unknown apps** for your browser). If upgrading from an older version and Android shows a conflict, uninstall the old app first (export history JSON beforehand if needed).
3. Tap **Install**, then launch **JAM Mock** from your app drawer.
4. Opens in **true sticky immersive fullscreen** (hides Android status bar clock and navigation bar; swipe edge briefly if needed). Supports PDF/JSON file picker, **Export/Import JSON**, **Download PDF**, always-visible **Submit** button with early-submission warning, and permanent offline history.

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

- **Minimal Scorecard & Automatic Answer-Key Re-scoring**
  - Clean, minimal light scorecard showing exam, exam name, date/time, score, percentage, accuracy, total, correct, wrong, skipped, marks gained, negative marks, and time used.
  - Tap **Change answer key** to upload a new key (PDF/JSON) or edit JSON directly, or tap any question's **Correct Answer** cell to edit a single key — marks recalculate and save automatically.
- **Permanent Unlimited Test History**
  - Saves **all** previous test results forever (`IndexedDB` + persistent storage request + `localStorage` cache) with **no test limit** and **no auto-deletion**.
  - Stores **Which exam**, **Exam name / Paper title**, **Date & time**, **Candidate name**, **Full marks breakdown**, **section-wise stats**, **every question's response/answer/time**, **answer key snapshot**, and cached PDFs.
  - Includes **Search** (when 6+ tests are saved), **Export JSON**, and **Import JSON** so you can back up and restore your full history across devices anytime, even years later.
- **TCS iON Exam Interface**
  - Sharp PDF rendering per question with pinch/scroll zoom, section tabs, question palette, timer, mark for review, virtual numeric keypad (NAT), scientific calculator, and anti-back/fullscreen warnings.
- **Privacy & Offline First**
  - Your PDFs, answer keys, and test history never leave your device.
  - Both the Android APK and the installed PWA work offline.

## Rebuild Android APK from Source

Requires Android SDK (API 35 & build-tools 35.0.0) and JDK 11+:

```bash
./android/build.sh
```

Output is written to `android/build/JAM-Mock-Test-Simulator-v1.2.1.apk` (a signing keystore is generated locally at `~/.jammock-release.keystore` if not present).

## Local Web Usage

Serve the folder over HTTP (required for Service Worker & PWA features):

```bash
python3 -m http.server 8000
```

Then open `http://localhost:8000`.
