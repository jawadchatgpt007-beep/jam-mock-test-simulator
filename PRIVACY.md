# Privacy Policy

*Last updated: 26 December 2026*

**JAM Mock Test Simulator** is built to respect student privacy completely.

## Summary

- **We collect zero personal data.**
- **No accounts, no sign-in, no cloud servers.**
- **No analytics, no ads, no tracking cookies.**
- **Everything stays on your device.**

## What Data Is Stored (On Your Device Only)

When you use JAM Mock Test Simulator, the following data is stored **exclusively inside your own browser or app sandbox** (`IndexedDB` and `localStorage`):

- Uploaded question paper PDFs and answer keys (PDF or JSON).
- Your exam settings (exam type, paper title, duration, layout preference, optional display name — removed from the Results card and exported PDFs).
- Your exam attempts, selected answers, time spent per question, marks, and permanent test history.
- Your light/dark theme preference.

None of this data is ever transmitted to us or any third party.

## Third-Party Requests (Web / PWA / Optional Fonts)

- **Native Android APK & iOS/iPadOS IPA:** Bundle `pdf.min.js`, `pdf.worker.min.js`, `jspdf.umd.min.js`, and `jspdf.plugin.autotable.min.js` directly inside the app so PDF parsing and report export work **100% offline**.
- **Optional styling/math CDNs:** `index.html` requests `Inter` / `Playfair Display` from Google Fonts and `KaTeX` from `cdnjs.cloudflare.com` when internet is available, with `<meta name="referrer" content="no-referrer">` enabled so page URLs are not sent as referrers. If offline or blocked, the app continues working with system fonts.
- **GitHub Pages hosting:** If you open the hosted web app (`https://jawadchatgpt007-beep.github.io/jam-mock-test-simulator/`), GitHub's standard static hosting infrastructure handles HTTPS delivery according to GitHub's Privacy Statement.
- **Manual update check (`Settings → Check for updates`):** Only when you tap **Check for updates**, the app fetches public release version metadata from GitHub (`api.github.com/repos/jawadchatgpt007-beep/jam-mock-test-simulator/releases/latest`). Zero personal data, test history, or PDFs are ever sent.

## Your Control Over Your Data

- **Export:** Tap **Export JSON** in Test History to download a full backup file of your saved tests.
- **Import:** Tap **Import JSON** to restore your history on any device.
- **Delete:** Tap the `×` button on any saved test card to permanently delete that test from your device.
- **Full wipe:** Clearing site data (Web/PWA) or uninstalling the app (Android/iOS) removes all locally stored data immediately.

## Children's Privacy

Because this app does not collect, transmit, or store any data on external servers, it is safe for students of all ages.

## Contact & Questions

Open an issue on the public GitHub repository: https://github.com/jawadchatgpt007-beep/jam-mock-test-simulator/issues
