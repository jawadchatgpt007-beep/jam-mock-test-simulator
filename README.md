# JAM Mock Test Simulator

A TCS iON–styled Computer-Based Test (CBT) simulator for **IIT JAM**, **GATE**, **CSIR NET**, **CUET PG**, and more. Upload any question paper PDF and an answer key (PDF or JSON) — **100% private, zero tracking, offline-first** across **Android**, **iPad / iPhone (native `.ipa`)**, and **Web / PWA**.

[![Public Repo](https://img.shields.io/badge/GitHub-Public-1F5FBF)](https://github.com/jawadchatgpt007-beep/jam-mock-test-simulator)
[![License: MIT](https://img.shields.io/badge/License-MIT-1D7A35)](LICENSE)
[![Security Policy](https://img.shields.io/badge/Security-Policy-0071E3)](SECURITY.md)
[![Privacy Policy](https://img.shields.io/badge/Privacy-Local--Only-6E6E73)](PRIVACY.md)

## Download App (`v1.10.7`)

| Platform | Download / Install | Fullscreen & Protection |
| --- | --- | --- |
| **Android (`.apk`)** | [**Download JAM-Mock-Test-Simulator-v1.10.7.apk**](https://github.com/jawadchatgpt007-beep/jam-mock-test-simulator/releases/latest/download/JAM-Mock-Test-Simulator-v1.10.7.apk) | True sticky immersive fullscreen (hides clock/date/nav bar), OS screenshot blocking (`FLAG_SECURE`), keep-awake, persistent signing key for in-place updates, 100% offline |
| **iPad / iPhone Native (`.ipa`)** | [**Download JAM-Mock-Test-Simulator-v1.10.7.ipa**](https://github.com/jawadchatgpt007-beep/jam-mock-test-simulator/releases/latest/download/JAM-Mock-Test-Simulator-v1.10.7.ipa) | True native fullscreen (`prefersStatusBarHidden = true` — hides iPadOS clock/date bar!), secure screenshot canvas + recording shield, keep-awake, 100% offline |
| **Web / PWA (Any Device)** | [**Open Live App**](https://jawadchatgpt007-beep.github.io/jam-mock-test-simulator/) | Offline PWA via Safari/Chrome with in-app **Settings → Check for updates** (*browser apps cannot hide iPadOS status bar or block iOS screenshots*) |
| **All Releases** | [**GitHub Releases**](https://github.com/jawadchatgpt007-beep/jam-mock-test-simulator/releases/latest) | `.apk`, `.ipa`, and offline `-web.zip` built automatically from source in GitHub Actions |

---

### Install Native iPad / iPhone App (`.ipa`) — Hides Date & Time Bar

Because Apple does not allow direct signed `.ipa` downloads from GitHub without a paid Apple Developer account, this release provides an **unsigned native Swift `.ipa`** that you sign onto your own iPad or iPhone in ~2 minutes using a free Apple ID:

1. Download [**JAM-Mock-Test-Simulator-v1.10.7.ipa**](https://github.com/jawadchatgpt007-beep/jam-mock-test-simulator/releases/latest/download/JAM-Mock-Test-Simulator-v1.10.7.ipa).
2. Install it using any standard iOS sideloading tool:
   - **Sideloadly** (Windows / macOS): Connect iPad/iPhone via USB → drag in the `.ipa` → enter your Apple ID → click **Start**.
   - **AltStore / SideStore** (Windows / macOS / on-device refresh): Open the `.ipa` inside AltStore/SideStore to install and auto-refresh.
   - **TrollStore** (supported iOS versions): Install permanently with no refresh needed.
3. On your iPad/iPhone, open **Settings → General → VPN & Device Management** → trust your developer email.
4. Launch **JAM Mock** from your Home Screen — it opens in **true edge-to-edge fullscreen** with **no clock, no date, no battery bar, and no Safari `×` button**.
   - *Free Apple ID signing note:* Apple requires re-signing every 7 days (AltStore/SideStore can refresh automatically over Wi-Fi). To update without losing data, re-install using the same Apple ID and Bundle ID.

### Install Android App (`.apk`)

1. Tap [**Download JAM-Mock-Test-Simulator-v1.10.7.apk**](https://github.com/jawadchatgpt007-beep/jam-mock-test-simulator/releases/latest/download/JAM-Mock-Test-Simulator-v1.10.7.apk).
2. Open the `.apk` file (allow **Install unknown apps** for your browser if prompted).
   - **In-place updates (no uninstall, no data loss):** Starting with `v1.8.0`, all releases use the exact same persistent signing key stored in GitHub Actions Secrets, so tapping **Settings → Check for updates** installs new versions straight over the old app with zero data loss. *(If upgrading once from an older pre-v1.8.0 build signed with a temporary key, export JSON backup first, uninstall the old app, then install `v1.10.7`.)*
3. Launch **JAM Mock** — runs in sticky immersive fullscreen with OS-level `FLAG_SECURE` screenshot/screen-recording blocking.

### Web / PWA Quick Install

1. Open **https://jawadchatgpt007-beep.github.io/jam-mock-test-simulator/**.
2. **Android (Chrome/Edge):** Tap **Install App** (or **⋮ → Add to Home screen**).
3. **iPad/iPhone (Safari):** Tap **Share → Add to Home Screen → Add**.

> **Notifications from other apps (WhatsApp, calls, etc.):** Neither Apple nor Google allows websites or normal apps to silence other apps' notifications automatically. Before starting an exam, enable **Do Not Disturb / Focus** on your device (and optionally **Guided Access** on iPad under **Settings → Accessibility → Guided Access** to lock into the app).

---

## Features

- **JAM Mode & Non-JAM Mixed Mode (Exact Order, Zero Question Edits)**
  - **JAM Mode (locked):** Enforces the actual IIT JAM pattern and duration (`180 min`, `IIT JAM`, Section A MCQ Q1–30, Section B MSQ Q31–40, Section C NAT Q41–60).
  - **Non-JAM Mode (mixed PDFs):** Automatically categorizes each question strictly by its corresponding answer key — single letter → **MCQ**, multiple letters → **MSQ**, numeric/range → **NAT**, `True`/`False`/`T`/`F` → **True/False** (with compact True/False buttons and `0` negative marking).
  - Always orders present sections strictly as **`MCQ → MSQ → NAT → True/False`** (omitting empty sections) while keeping every PDF question **100% untouched** (never alters a word).
  - Full `True/False` support across PDF/JSON key import, Exam UI, Edit Answer Key bottom sheet/side panel, Results, and PDF export.
- **Native Fullscreen Exam Lock (`Android APK` & `iOS/iPadOS IPA`)**
  - **iPad/iPhone `.ipa`**: Hides system status bar (`prefersStatusBarHidden = true`), defers edge gestures (`preferredScreenEdgesDeferringSystemGestures = .all`), prevents iPad split-view chrome (`UIRequiresFullScreen = true`), blanks screenshots via a secure canvas (`isSecureTextEntry = true`), shields screen recording/AirPlay mirroring & app-switcher thumbnails, triggers a warning on screenshot events, and keeps the screen awake.
  - **Android `.apk`**: Sticky immersive fullscreen hiding status & navigation bars, OS `FLAG_SECURE` screenshot/recording blocking, `FLAG_KEEP_SCREEN_ON`, and HTTPS-only WebView hardening.
  - Both native apps bundle `pdf.js` and `jsPDF` locally for **100% offline PDF viewing and PDF result export**.
- **Apple-Inspired Result Screen & Interactive Key Editor**
  - Clean, spacious white card (`28 px` corners) on `#F5F5F7` designed for **phone (`390 px`)**, **iPad portrait (`834 px`)**, and **iPad landscape (`1194 px`)** with score ring left and tiles + summary right.
  - Smooth staggered entrance, `900 ms` score count-up & ring draw (animating from old values to new after key edits), gentle spring tiles, and full `prefers-reduced-motion` support.
  - **Section breakdown Bento Grid** with animated mini accuracy rings, stacked emerald/crimson/amber bars, distinct type accents, and missing-key indicator chips.
  - **Interactive high-contrast Question map** sorted from `1` with status filter pills (`All`, `Correct`, `Wrong`, `No key`, `Skipped`) that smoothly spotlight matching tiles.
  - Quiet **`Edit answer key`** link opens a **bottom sheet (phone)** or **side panel (iPad)** with question-number search, MCQ/MSQ/NAT/True-False/MTA editing, changed-row highlighting & counter, `"Key edited"` badge, `"Result updated · old → new"` toast, and error retry preserving edits.
  - Inline **Edit exam name** (`60`-char limit with counter & toast).
  - Clean results header (no `"John Smith"` displayed on Results card or exported PDF).
- **Per-Question Time Tracking (After Result Only)**
  - Displays time spent on each question inside the Question Bottom Sheet and in a **`Time`** column of the exported PDF — **never shown during the exam**.
- **Direct Home ↔ Results Switching**
  - **`Results`** button in the Home header opens results directly without starting an exam, and **`Home`** on Results jumps straight back.
- **TCS iON Exam Interface**
  - Sharp PDF rendering per question with pinch/scroll zoom, horizontally scrollable section tabs, **`Previous`** button beside **`Save & Next`**, question palette, timer, mark for review, virtual numeric keypad (NAT), scientific calculator, always-visible **`Submit`** button with early-submission warning, and anti-back/leave warnings.
- **Permanent Unlimited Test History**
  - Saves **all** tests forever (`IndexedDB` + persistent storage request + `localStorage` cache) with **no test cap**, mini progress rings, active `Current` indicator, **Search** (when 6+ tests are saved), **Export**, **Import**, and delete confirmation.

---

## Security & Privacy

- **[SECURITY.md](SECURITY.md)** — Responsible disclosure, Android/iOS hardening details, calculator allowlist, reproducible CI builds, and known OS limitations.
- **[PRIVACY.md](PRIVACY.md)** — Zero data collection, no accounts, no analytics/trackers, local-only storage, and user data controls.
- **[LICENSE](LICENSE)** — MIT License.

---

## Build from Source

### Android APK (`ubuntu` / `macOS`)
Requires Android SDK (API 35 & build-tools 35.0.0) and JDK 11+:
```bash
./android/build.sh
# Output: android/build/JAM-Mock-Test-Simulator-v1.10.7.apk
```

### Native iOS / iPadOS IPA (`macOS` with Xcode)
Requires Xcode 15+ and [XcodeGen](https://github.com/yonaskolb/XcodeGen) (`brew install xcodegen`):
```bash
./ios/build_ipa.sh
# Output: ios/build/JAM-Mock-Test-Simulator-v1.10.7.ipa
```

To sign and run directly on your own connected iPad/iPhone via Xcode:
```bash
cd ios && xcodegen generate && open JAMMock.xcodeproj
```
Select your Apple ID under **Signing & Capabilities → Team**, change the Bundle Identifier if needed, and press **Run**.

### Local Web Preview
```bash
python3 -m http.server 8000
# Open http://localhost:8000
```

---

## Recent Release History

- **`v1.10.7`**: Replaced the 6 result stat boxes with a single clean, unified **`Performance summary`** card featuring a header **`attempted / total`** pill (or **`Pending key`** before a key is loaded), crisp semantic icon badges, **`Correct`** and **`Incorrect`** rows with **`count / total`** and smooth animated emerald/crimson progress bars (**without** percentage captions), a **`Negative marks`** row, and a **`Time`** row. Supports Light/Dark themes, subtle row hover wash, zero vanish/flicker, and `prefers-reduced-motion`.
- **`v1.10.6`**: Fixed the hover-leave vanish bug on **`Correct`**, **`Incorrect`**, and **`Negative`** metric cards (auto-clears `.ap-enter` after entrance and removes `animation: none` from `:hover`, so opacity stays permanently `1` with zero flicker or vanish). Removed the **`Skipped`** box from the summary strip, creating a balanced **`3 × 2`** grid (`Correct / Incorrect / Negative` over `Total / Attempted / Time`) across all screen sizes. Redesigned all 6 boxes with an **iPhone Liquid Glass** look — frosted optical translucency (`backdrop-filter: blur(22px) saturate(190%)`), subtle drifting color caustics behind the panes, crisp multi-layer specular glass rims, curved glossy top sheen, diagonal liquid light sweep on hover, breathing colored shadows, and full Light/Dark & `prefers-reduced-motion` support.
- **`v1.10.5`**: Added **animated ambient & hover colored shadow effects** to the three Result metric tabs (**`Correct`**, **`Incorrect`**, **`Negative`** — staggered subtle emerald/crimson/rose breathing glow, smooth elevated hover lift with deep colored shadow, crisp active press, dark-mode glows, and full `prefers-reduced-motion` support). Upgraded the four summary strip items (**`Total`**, **`Attempted`**, **`Skipped`**, **`Time`**) into cohesive elevated **mini-cards** with tinted rounded icon badges, responsive `2×2` grid on narrow phones and `4×1` on tablets/desktop, subtle hover lift, staggered entrance, and Light/Dark theme support. Removed the **`Unatt.`** column from the **Section performance** table in exported PDFs (both lossless vector `pdf-lib` and `jsPDF` fallback).
- **`v1.10.4`**: Fixed **Settings → Check for updates** for both **saved local HTML files (`file://`)** and **Web/PWA (`https://`)**. Local HTML files are now detected as **`Local HTML File`** — clicking Update fetches the full latest standalone HTML from GitHub and overwrites your existing file in place via the browser Save dialog on Chrome/Edge (or downloads it with the exact filename as fallback), plus offers a 1-click **Open Live Web App** link. Web/PWA updates now clear static Cache Storage, force-reload `index.html`/`sw.js` bypassing HTTP disk cache, unregister stale service workers, use `cache: 'no-cache'` on navigation in `sw.js`, and handle Back/Forward bfcache restores via `pageshow`. Releases now also attach the standalone `JAM-Mock-Test-Simulator-vX.Y.Z.html` file directly.
- **`v1.10.3`**: Made exported PDFs **minimalist** across both `pdf-lib` vector and `jsPDF` exports — removed the `"Question-by-Question Review Booklet"` box and decorative header bar/instructions on Page 1; grouped the hyperlinked **Question map** cleanly under **`MCQ`**, **`MSQ`**, **`NAT`** (and **`True/False`** if present) with **stronger red/green contrast**; and replaced the boxed question header & giant red/green answer rectangles on pages `2..N+1` with a clean two-line typographic header + single hairline divider (+54 pt more room for the question).
- **`v1.10.2`**: Redesigned **Correct / Incorrect / Negative** result tiles into clean executive bordered metric cards with subtle top accent bars and single-line labels (no awkward wrapping). Updated **Section breakdown** sheet to show all questions in **strict numeric order** (`Q1 → QN`) with **no answer options/keys** (key & options stay inside each tapped question sheet as before) and gently increased red/green/slate contrast. Added a **hyperlinked Question Map** of colored square tiles (green / red / slate / amber) on **Page 1** of exported PDFs (both lossless vector `pdf-lib` and `jsPDF` fallback) — clicking any square jumps straight to that question's page, and a **`Back to Map`** footer link on every question page jumps back to Page 1.
- **`v1.10.1`**: Completely removed the 3,000-line scroll-reactive code animation backdrop and corner line counter HUD, restoring the clean solid Home and Results backgrounds while keeping **Share result & PDF** and the clickable **Section breakdown** sheet unchanged.
- **`v1.10.0`**: Added **Share** button beside **Download PDF** on Results (shares **both** the formatted result summary text AND the generated PDF together via Android native share sheet using dependency-free `PdfShareProvider`, iOS/iPadOS `UIActivityViewController`, Web Share API `files`, or clipboard + PDF download fallback); made every **Section performance** card clickable to open a **Section breakdown** sheet clearly listing **Correct**, **Incorrect**, **No key**, and **Unattempted** questions with filter chips and direct tap-to-inspect question sheets; and added a smooth **3,000-line scroll-reactive code animation** canvas + corner line HUD (`LN 0001 / 3000`) on Home and Results (reverses smoothly when scrolling up, supports Light/Dark themes and reduced motion, and stays hidden during active exams).
- **`v1.9.9`**: **Explicit answer-key type labels (`MCQ` / `MSQ` / `NAT` / `TF`) now always decide categorization** — `inferTypeFromKey()` now checks `normType(k.type)` first before inferring from the answer shape, so single-option MSQs (like `31 MSQ A`) stay **MSQ** (2 marks, 0 negative) instead of being downgraded to MCQ (also fixed post-exam key edits via `editSingleKey`). Upgraded `keyFromLines()` to parse `MCQ`/`MSQ`/`NAT`/`TF` in more PDF/text layouts (punctuation/pipes/dashes/parens, spaced MSQ options like `A C`, answer-before-type rows like `1 B MCQ` or `7 2.4 to 2.6 NAT`, multi-row lines, section-header inheritance, and guarded `reSec` so marks digits are never misread as answers). Added `.txt` fallback in `loadKeyFile()`, JSON key aliases (`qtype`, `kind`, `questionType`, `correct`), and live **per-type count breakdown** on Home after loading a key (`Answer key loaded: N answers (X MCQ, Y MSQ, Z NAT) · K typed`). Clarified per-section percentage wording (`33.33% of total MCQs`, `50% of total NATs`) in Home/Instructions/Settings.
- **`v1.9.8`**: Restored compact **JAM Mode / Non-JAM Mode** toggle on Home (while keeping duration editable in both modes, and keeping `Which exam`, `Candidate name`, and bottom paragraph removed). **JAM Mode (60 Qs):** locks strictly in order — Q1–10 MCQ (1 mark, −1/3), Q11–30 MCQ (2 marks, −2/3), Q31–40 MSQ (2 marks, 0), Q41–50 NAT (1 mark, 0), Q51–60 NAT (2 marks, 0; total 100 marks). **JAM Mode (other counts):** auto-groups `MCQ → MSQ → NAT → True/False` with MCQ 33.33% 1m (−1/3) / 66.67% 2m (−2/3), MSQ 2m (0), NAT 50% 1m / 50% 2m (0), TF 2m (0). **Non-JAM Mode (any count):** auto-groups `MCQ → MSQ → NAT → True/False` with **all questions carrying 2 marks** (MCQ −2/3, MSQ/NAT/TF 0). Also persists & restores `examMode` in saved state, history, and `rescoreR`.
- **`v1.9.7`**: Fixed the **"59 of 60 questions loaded"** bug (`buildPerPage()` now keeps real 2nd questions on shared pages instead of dropping them, `classify()` no longer drops questions near top/bottom margins or with alternate prefixes, `buildQuestions()` adds a targeted gap-fill recovery pass, `buildAll()` compares both layouts in auto mode, and `keyFromLines()` parses compact MSQ like `AC`, en-dash NAT ranges like `1.20 – 1.40`, optional marks, and `Q>100`); added a **pre-exam integrity check** banner + warning modal before **Start test** listing any missing question or unmatched key; fixed proportional Times Roman clipping in `xAt`/`xEnd`/`qTextX`; added extra vertical margin between questions & options during the exam and in downloadable PDFs; and hid `True/False` from the Result key editor when a test has no True/False questions.
- **`v1.9.6`**: Streamlined to **one single flexible mode** (removed mode toggle, `Which exam`, `Candidate name`, bottom paragraph, and moved **Answer key JSON format** into **Settings**); Duration and question counts are unlocked; added **dynamic marking scheme** (`MCQ`: 33.3% 1 mark/−1/3, 66.7% 2 marks/−2/3; `MSQ`: all 2 marks/0; `NAT`: 50% 1 mark/0, 50% 2 marks/0; `True/False`: 2 marks/0); **Results** header now shows only the auto-detected exam name + date & time, adds **Percentage marks** and **Attempted** count, and shows **unattempted** in **Section performance**; reverted enlarged exam text and extra `A–D` column during the exam while keeping **`(A)` `(B)` `(C)` `(D)`** parenthesized labels and **`MCQ`/`MSQ`/`NAT`**-only badges in the lossless vector PDF.
- **`v1.9.5`**: Fixed screenshot protection so screenshots are **disallowed only during an active exam** (allowed before and after exam on Android & iOS); removed the wasted bottom **Version** bar and hid the **Useful Data / Instructions / Question Paper** bar on Home & Results while making it sleek and single-row during the exam (+84 px more reading height on phone!); **auto-detects Exam name / Paper title** from the uploaded question paper filename (without `.pdf`) and preserves it over answer-key metadata; fixed `rescoreR` type re-inference & canvas cache clearing in Non-JAM Mode, fixed `getReviewContext` mode/key snapshot restoration, fixed `Marks` spacing on mobile, and upgraded vector PDF export to embed each source page once with native PDF clipping + CropBox support + auto-fitted titles/footers (200× smaller than raster PDFs, 100% sharp at any zoom).
- **`v1.9.4`**: Upgraded **Download PDF** to **100% lossless vector PDF embedding** via bundled `pdf-lib` (razor-sharp at any zoom, identical to your uploaded PDF, ~60× smaller file size, with lossless PNG fallback), removed option boxes & red/green option tints; during the exam, **always shows `A B C D`** vertically centered on the exact same midline as each option with slightly larger text; updated **Non-JAM Mode** marking so all **MCQ = 2 marks / −2/3 negative**, **MSQ = 2 marks / 0 negative**, and **NAT = 2 marks / 0 negative** even when questions are out of order.
- **`v1.9.3`**: Android app now uses **exam-only fullscreen** — normal status & navigation bars stay visible on **Home** and **Results** (with proper Android 15 system-bar insets padding), immersive fullscreen activates only when the exam starts, and exits automatically the moment the exam ends.
- **`v1.9.2`**: Upgraded **Download PDF** into a clean review booklet with a summary cover page followed by **strictly one question per page** (in order from Q1), embedding each actual PDF question image (stem + highlighted A–D options or full question crop), **Correct / Wrong / Skipped** status badge with marks, **time spent on the top right side only**, **Option you picked**, and **Correct option**.
- **`v1.9.1`**: Redesigned **Section performance** cards to a clean, minimal white layout with header count pill (`● N sections`), neutral monospace question-range pill (`Q1–17`), large crisp monospace score with smooth count-up animation, slim segmented progress bar with hairline tick marks underneath, staggered soft status pills (`● N correct`, `● N wrong`, `● N no key`, or `attempted`/`skipped` when no key exists), hover lift, full Dark Mode support, and `prefers-reduced-motion` support; removed the **Question map** section completely; tucked **Test History** behind a compact **History** toggle button (with saved count badge & `Hide ×`) on both Home (before exam) and Results (after exam).
- **`v1.9.0`**: Completely redesigned lower Results sections with Apple-inspired **Section breakdown Bento Grid** (animated mini accuracy rings, color-coded accents, stacked emerald/crimson/amber bars, and missing-key chips), interactive **Question map** with status filter pills (`All`, `Correct`, `Wrong`, `No key`, `Skipped`) that spotlight matching tiles, refined high-contrast rounded-square matrix, and sleek **Test History** cards with mini progress rings and `Current` badge (all respecting `prefers-reduced-motion` and Light/Dark themes).
- **`v1.8.0`**: Added **Settings** modal (accessible from Home header and Results menu) with **Check for updates / Update now** across Web/PWA (refreshes static cache only without touching `IndexedDB` or `localStorage`), Android APK (persistent signing key stored in GitHub Actions Secrets so all future APK updates install right over the old app with zero uninstall and zero data loss), and iOS/iPadOS `.ipa`; added Quick Backup/Restore + Results Theme toggle inside Settings; restored public GitHub Pages hosting so the live link and APK downloads work on all devices.
- **`v1.7.1`**: Sorted Question map, Question bottom-sheet prev/next, Edit answer key panel, and exported PDF review table strictly in numeric order starting from **1**; boosted Question map contrast (solid colors, crisp borders, bold numerals in light & dark themes); removed the **Question review** section completely (tap any tile or **Review skipped** to open the question sheet directly).
- **`v1.7.0`**: Added **JAM Mode** (locked 180 min IIT JAM pattern) vs **Non-JAM Mode** (auto-categorizes mixed PDFs from the answer key in exact **`MCQ → MSQ → NAT → True/False`** order while keeping every PDF question 100% untouched), full `True/False` support (key parsing, compact buttons, `0` negative marks, Edit Answer Key panel, Results, PDF export), scrollable mobile section tabs, and fixed narrow-screen `Question Type` / `Marks` header overlap + toast cleanup.
- **`v1.6.0`**: Added native Swift iOS/iPadOS `.ipa` app (`ios/`, true fullscreen hiding date/time bar, secure screenshot canvas, recording/app-switcher shield, offline bundled PDF.js/jsPDF, Share Sheet export), automated macOS GitHub Actions `.ipa` build, `<meta name="referrer" content="no-referrer">`, native screenshot warning hook, plus `SECURITY.md`, `PRIVACY.md`, `LICENSE`, and updated `README.md`.
- **`v1.5.0`**: Removed candidate name from Results/PDF, added per-question time spent post-result (review rows, bottom sheet, PDF), fixed iPad status bar overlap, added Android `FLAG_SECURE` + `FLAG_KEEP_SCREEN_ON`.
- **`v1.4.0`**: Apple-inspired result screen (`28 px` card, animated score ring, Edit Answer Key bottom sheet/side panel), exam `Previous` button next to `Save & Next`, direct `Home ↔ Results` navigation.
- **`v1.3.0`**: Responsive phone/iPad layout, inline rename, JAM-only logo (removed yellow line & `"MOCK"`).
- **`v1.2.1`**: Fixed Android launch crash (`getInsetsController()` after `setContentView`).
- **`v1.2.0`**: Fullscreen manifest + always-visible `Submit` button with early-submission warning.
- **`v1.1.0`**: Minimal scorecard, automatic answer-key re-scoring, unlimited permanent `IndexedDB` history.
- **`v1.0.0`**: Initial PWA + Android APK + GitHub Actions release pipeline.
