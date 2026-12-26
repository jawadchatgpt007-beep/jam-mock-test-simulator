# JAM Mock Test Simulator

A TCS iON–styled Computer-Based Test (CBT) simulator for **IIT JAM**, **GATE**, **CSIR NET**, **CUET PG**, and more. Upload any question paper PDF and an optional answer key (PDF or JSON) — everything stays private and works offline on your device.

## Download App

| Platform | Download / Install | Notes |
| --- | --- | --- |
| **Android (APK)** | [**Download JAM-Mock-Test-Simulator-v1.5.0.apk**](https://github.com/jawadchatgpt007-beep/jam-mock-test-simulator/releases/latest/download/JAM-Mock-Test-Simulator-v1.5.0.apk) | Direct signed APK (~704 KB), true immersive fullscreen, OS screenshot blocking (`FLAG_SECURE`), offline from first launch |
| **iPhone / iPad (iOS / iPadOS)** | [**Open Web App to Install**](https://jawadchatgpt007-beep.github.io/jam-mock-test-simulator/) | Open in **Safari → Share → Add to Home Screen → Add** for a standalone offline app |
| **All Releases** | [**GitHub Releases**](https://github.com/jawadchatgpt007-beep/jam-mock-test-simulator/releases/latest) | Includes Android APK and offline web bundle (`.zip`) |

### Android APK Install Steps
1. Tap [**Download JAM-Mock-Test-Simulator-v1.5.0.apk**](https://github.com/jawadchatgpt007-beep/jam-mock-test-simulator/releases/latest/download/JAM-Mock-Test-Simulator-v1.5.0.apk).
2. Open the downloaded `.apk` file (if prompted, allow **Install from this source** / **Unknown apps** for your browser). If upgrading from an older version and Android shows a conflict, uninstall the old app first (export history JSON beforehand if needed).
3. Tap **Install**, then launch **JAM Mock** from your app drawer.
4. Opens in **true sticky immersive fullscreen** (hides Android status bar clock and navigation bar) with **OS-level screenshot & screen-recording blocking (`FLAG_SECURE`)** and **screen keep-awake**. Enable Android **Do Not Disturb** before starting to silence notifications from other apps.

### Android PWA Alternative (No APK Prompt)
1. Open **https://jawadchatgpt007-beep.github.io/jam-mock-test-simulator/** in **Chrome** (or Edge).
2. Tap **Install App** in the header (or **⋮ Menu → Install app / Add to Home screen**).

### iPhone / iPad Install Steps
1. Open **https://jawadchatgpt007-beep.github.io/jam-mock-test-simulator/** in **Safari**.
2. Tap the **Share** button (square with an arrow pointing up).
3. Scroll down and tap **Add to Home Screen** → **Add**.
4. Launch **JAM Mock** from your Home Screen icon for a standalone offline app with an opaque status bar that never overlaps the exam header.

> **Important iPadOS limits (set by Apple):** Safari and Home Screen web apps cannot hide the iPadOS clock/date bar, cannot block iOS screenshots, and cannot silence notifications from other apps like WhatsApp. For a locked exam environment on iPad, turn on **Control Center → Focus → Do Not Disturb** (silences all popups) and **Settings → Accessibility → Guided Access** (locks into the app). Truly hiding the iPadOS status bar and blocking iPad screenshots requires a native Xcode/Swift app.
>
> **Why is there no direct `.ipa` file for iPhone/iPad?** Apple does not allow direct `.ipa` app downloads from GitHub without a paid Apple Developer signature.

## Features

- **Apple-Inspired Result Screen & Interactive Key Editor**
  - Clean, spacious white card (`28 px` corners) designed for **phone (390 px)**, **iPad portrait (834 px)**, and **iPad landscape (1194 px)** with score ring left and tiles + summary right.
  - Smooth staggered entrance animations, `900 ms` score count-up & ring draw (animates from old values to new after a key edit), and spring tiles — all respecting `prefers-reduced-motion`.
  - Shows **time spent on each question** after submission (in every review row, inside the Question Bottom Sheet, and in the exported PDF) — never during the exam.
  - Tap **Edit answer key** to open a bottom sheet (phone) or side panel (iPad) with question-number search, MCQ/MSQ/NAT/MTA controls, live changed-question highlighting & counter, `"Key edited"` badge, and `"Result updated · old → new"` toast.
  - Direct **Results** button on the Home page and **Home** button on the Results page to switch freely without starting an exam.
- **Permanent Unlimited Test History**
  - Saves **all** previous test results forever (`IndexedDB` + persistent storage request + `localStorage` cache) with **no test limit** and **no auto-deletion**.
  - Stores **Which exam**, **Exam name / Paper title**, **Date & time**, **Full marks breakdown**, **section-wise stats**, **every question's response/answer/time**, **answer key snapshot**, and cached PDFs.
  - Includes **Search** (when 6+ tests are saved), **Export JSON**, and **Import JSON** so you can back up and restore your full history across devices anytime, even years later.
- **TCS iON Exam Interface**
  - Sharp PDF rendering per question with pinch/scroll zoom, section tabs, **Previous** button right next to **Save & Next**, question palette, timer, mark for review, virtual numeric keypad (NAT), scientific calculator, always-visible **Submit** button with early-submission warning, and anti-back/fullscreen warnings.
- **Privacy & Offline First**
  - Your PDFs, answer keys, and test history never leave your device.
  - Both the Android APK and the installed PWA work offline.

## Rebuild Android APK from Source

Requires Android SDK (API 35 & build-tools 35.0.0) and JDK 11+:

```bash
./android/build.sh
```

Output is written to `android/build/JAM-Mock-Test-Simulator-v1.5.0.apk` (a signing keystore is generated locally at `~/.jammock-release.keystore` if not present).

## Local Web Usage

Serve the folder over HTTP (required for Service Worker & PWA features):

```bash
python3 -m http.server 8000
```

Then open `http://localhost:8000`.
