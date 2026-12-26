# JAM Mock Test Simulator

A TCS iON–styled Computer-Based Test (CBT) simulator for **IIT JAM**, **GATE**, **CSIR NET**, **CUET PG**, and more. Upload any question paper PDF and an optional answer key (PDF or JSON) — everything stays private and works offline on your device.

## Download App

| Platform | Download / Install | Notes |
| --- | --- | --- |
| **Android (APK)** | [**Download JAM-Mock-Test-Simulator-v1.3.0.apk**](https://github.com/jawadchatgpt007-beep/jam-mock-test-simulator/releases/latest/download/JAM-Mock-Test-Simulator-v1.3.0.apk) | Direct signed APK (~699 KB), true immersive fullscreen, 100% offline from first launch |
| **iPhone / iPad (iOS / iPadOS)** | [**Open Web App to Install**](https://jawadchatgpt007-beep.github.io/jam-mock-test-simulator/) | Open in **Safari → Share → Add to Home Screen → Add** for a standalone offline app |
| **All Releases** | [**GitHub Releases**](https://github.com/jawadchatgpt007-beep/jam-mock-test-simulator/releases/latest) | Includes Android APK and offline web bundle (`.zip`) |

### Android APK Install Steps
1. Tap [**Download JAM-Mock-Test-Simulator-v1.3.0.apk**](https://github.com/jawadchatgpt007-beep/jam-mock-test-simulator/releases/latest/download/JAM-Mock-Test-Simulator-v1.3.0.apk).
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
4. Launch **JAM Mock** from your Home Screen icon for a standalone offline app with no browser address bar.

> **Note on iPadOS top clock/date bar:** Apple forbids Safari Home Screen web apps from hiding the system time/date/battery status bar (only native Xcode apps can set `prefersStatusBarHidden`). To hide the status bar while taking a mock test on iPad, open the site in the **Safari browser** and tap **Full screen** at the top right.
>
> **Why is there no direct `.ipa` file for iPhone/iPad?** Apple does not allow direct `.ipa` app downloads from GitHub without a paid Apple Developer signature.

## Features

- **Responsive Exam Result Card & Automatic Re-scoring**
  - Clean, reusable result card designed for **phone (390 px)**, **iPad portrait (834 px)**, and **iPad landscape (1194 px, 40/60 two-column layout)**.
  - Displays exam badge, inline-editable exam name (60-char limit with counter and toast feedback), candidate name, date/time, paper name, score panel with progress bar & accuracy, Correct / Incorrect / Negative tiles, and Total / Skipped / Time summary.
  - Handles **Score pending** (no answer key) cleanly with `"—"` placeholders and an **Add answer key** button.
  - Tap **Change answer key** to upload a new key (PDF/JSON) or edit JSON directly, or tap any question's edit icon to edit a single key — marks recalculate and save automatically.
  - Includes clean light **Download PDF**, section performance cards, interactive question map, **Review skipped** shortcut, sticky filter chips, and a Question Bottom Sheet.
- **Permanent Unlimited Test History**
  - Saves **all** previous test results forever (`IndexedDB` + persistent storage request + `localStorage` cache) with **no test limit** and **no auto-deletion**.
  - Stores **Which exam**, **Exam name / Paper title**, **Date & time**, **Candidate name**, **Full marks breakdown**, **section-wise stats**, **every question's response/answer/time**, **answer key snapshot**, and cached PDFs.
  - Includes **Search** (when 6+ tests are saved), **Export JSON**, and **Import JSON** so you can back up and restore your full history across devices anytime, even years later.
- **TCS iON Exam Interface**
  - Sharp PDF rendering per question with pinch/scroll zoom, section tabs, question palette, timer, mark for review, virtual numeric keypad (NAT), scientific calculator, always-visible **Submit** button with early-submission warning, and anti-back/fullscreen warnings.
- **Privacy & Offline First**
  - Your PDFs, answer keys, and test history never leave your device.
  - Both the Android APK and the installed PWA work offline.

## Rebuild Android APK from Source

Requires Android SDK (API 35 & build-tools 35.0.0) and JDK 11+:

```bash
./android/build.sh
```

Output is written to `android/build/JAM-Mock-Test-Simulator-v1.3.0.apk` (a signing keystore is generated locally at `~/.jammock-release.keystore` if not present).

## Local Web Usage

Serve the folder over HTTP (required for Service Worker & PWA features):

```bash
python3 -m http.server 8000
```

Then open `http://localhost:8000`.
