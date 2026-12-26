# JAM Mock Test Simulator

A TCS iON–styled Computer-Based Test (CBT) simulator for **IIT JAM**, **GATE**, **CSIR NET**, **CUET PG**, and more. Upload any question paper PDF and an optional answer key (PDF or JSON) — everything runs locally and offline on your device.

## Live App (Install on Android, iPhone & iPad)

Open the live GitHub Pages URL:
**https://jawadchatgpt007-beep.github.io/jam-mock-test-simulator/**

### Install on Android (Phone / Tablet)
1. Open the link above in **Chrome** (or Edge).
2. Tap the **Install App** button in the top bar (or **⋮ Menu → Install app / Add to Home screen**).
3. Tap **Install**. The app appears in your app drawer and runs full-screen offline.

### Install on iPhone / iPad (iOS / iPadOS)
1. Open the link above in **Safari**.
2. Tap the **Share** button (square with an arrow pointing up).
3. Scroll down and tap **Add to Home Screen** → **Add**.
4. Launch **JAM Mock** from your Home Screen icon for a full-screen, no-browser-bar app experience that works offline.

> **Note on iOS/iPad:** Apple does not allow direct `.ipa` app downloads from GitHub without a paid Apple Developer certificate. Installing via Safari **Add to Home Screen** gives you a permanent, full-screen standalone app with offline support and local storage. On Android, Chrome installs it directly as a WebAPK app in your app drawer (and the GitHub Pages URL can also be wrapped into an APK/AAB via [PWABuilder](https://www.pwabuilder.com) if desired).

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
  - Service Worker caches the app shell and PDF engine so the installed app works offline.

## Local Usage

Serve the folder over HTTP (required for Service Worker & PWA features):

```bash
python3 -m http.server 8000
```

Then open `http://localhost:8000`.
