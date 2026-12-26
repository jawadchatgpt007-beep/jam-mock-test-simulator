# Security Policy

## Supported Versions

| Version | Supported |
| --- | --- |
| `1.6.x` (latest) | Yes |
| `< 1.6.0` | Upgrade to latest release |

## Reporting a Vulnerability

If you discover a security issue in **JAM Mock Test Simulator**, please report it responsibly:

1. **Preferred:** Open a private Security Advisory on GitHub under this repository's **Security → Advisories → Report a vulnerability** tab.
2. Do **not** post exploit details publicly before a fix is released.
3. Please include the platform (`Android APK`, `iOS/iPadOS IPA`, or `Web/PWA`), app version, and clear steps to reproduce.

## Security Architecture & Controls

JAM Mock Test Simulator is designed to be **local-first with zero backend**:

- **No servers, accounts, or databases:** All uploaded PDFs, answer keys, responses, and test histories stay entirely on the user's device (`IndexedDB` + `localStorage`).
- **No hardcoded secrets or API keys:** The codebase contains no tokens, credentials, analytics keys, or tracking SDKs.
- **Referrer privacy:** `<meta name="referrer" content="no-referrer">` prevents leaking page URLs to third-party font/CDN hosts.
- **Android hardening (`android/`):**
  - `FLAG_SECURE` blocks OS screenshots, screen recordings, and app-switcher preview thumbnails.
  - `FLAG_KEEP_SCREEN_ON` prevents accidental screen lock mid-exam.
  - `android:usesCleartextTraffic="false"` enforces HTTPS only.
  - `setAllowFileAccess(false)` disables arbitrary `file://` reads inside WebView.
  - `setMixedContentMode(MIXED_CONTENT_NEVER_ALLOW)` blocks insecure mixed content.
  - Only the `INTERNET` permission is requested (no camera, mic, contacts, location, or broad storage permissions).
  - APK binaries are built directly from source in GitHub Actions and verified with APK Signature Scheme **v2 + v3**.
- **iOS / iPadOS native hardening (`ios/`):**
  - Runs strictly inside an app-scoped `WKURLSchemeHandler` (`jammock://app/`) with path-traversal protection outside the bundled `www/` directory.
  - `UIStatusBarHidden = true`, `prefersStatusBarHidden = true`, `UIRequiresFullScreen = true`, and `preferredScreenEdgesDeferringSystemGestures = .all` hide the system date/time bar and reduce accidental exits.
  - Places `WKWebView` inside a non-focusable secure `UITextField` canvas (`isSecureTextEntry = true`) to blank system screenshots, plus a native privacy shield triggered on `UIScreen.capturedDidChangeNotification` (screen recording / AirPlay mirroring) and `willResignActiveNotification` (app switcher snapshot).
  - Observes `UIApplication.userDidTakeScreenshotNotification` to alert the user and log an exam warning.
  - `UIFileSharingEnabled = false` and `LSSupportsOpeningDocumentsInPlace = false` keep app storage sandboxed unless the user explicitly exports via the system Share Sheet.
- **Calculator sandboxing:** The built-in scientific calculator validates expressions against a strict character and identifier allowlist before evaluation.
- **No external script execution for PDFs/results in native apps:** `pdf.min.js`, `pdf.worker.min.js`, `jspdf.umd.min.js`, and `jspdf.plugin.autotable.min.js` are bundled locally inside both the APK and IPA.

## Known Notes & Platform Limitations

- **GitHub Actions ephemeral signing:** Android APKs published on GitHub Releases are signed with a fresh ephemeral keystore per CI build. If Android rejects an in-place upgrade over an older release, export your history JSON first, uninstall the old app, then install the new APK.
- **Unsigned iOS/iPadOS `.ipa`:** Because Apple restricts direct signed `.ipa` distribution to paid Apple Developer accounts / App Store, the release `.ipa` is unsigned and must be signed locally with your own Apple ID via **AltStore**, **SideStore**, **Sideloadly**, or **Xcode**.
- **Cross-app notifications:** Neither Android nor iOS/iPadOS permits normal apps or websites to automatically mute other apps' notification banners (e.g., WhatsApp, phone calls). Enable **Do Not Disturb** / **Focus** before starting an exam.
- **Web/PWA browser limitations:** When used in Safari/Chrome/Brave (rather than the native `.apk` or `.ipa`), browsers cannot hide the iPadOS clock/date bar or block OS screenshots.
- **Third-party CDNs (Web/PWA only):** The hosted web app references Google Fonts (`Inter`, `Playfair Display`) and KaTeX (`cdnjs.cloudflare.com`) for optional styling/math formatting; the app continues working offline with graceful fallback fonts if blocked or offline.
- **Android `allowBackup`:** `android:allowBackup="true"` is currently left enabled so device backups can preserve local test history if desired; users can disable OS backup or keep encrypted device backups enabled.
- **Content Security Policy note:** A restrictive `<meta http-equiv="Content-Security-Policy">` is intentionally omitted on static GitHub Pages so `pdf.js` Web Workers (`blob:`), KaTeX web fonts, and the allowlist-guarded calculator work cleanly across browsers.

## Supply-Chain & Reproducibility

Every binary release (`.apk`, `.ipa`, `-web.zip`) is built directly from this public repository's `main` branch via [`.github/workflows/release.yml`](.github/workflows/release.yml). You can inspect the exact build logs in GitHub Actions or rebuild locally using `./android/build.sh` and `./ios/build_ipa.sh`.
