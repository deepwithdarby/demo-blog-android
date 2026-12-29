# Demo Blog — Native Android App

A 100% native Android application (Kotlin + Jetpack Compose + Material 3 — **no WebView, no PWA**) converted directly from the vintage newspaper editorial Blogger site at https://cjcjchchccu.blogspot.com/.

## Design Parity
- **Palette**: Warm parchment (`#ECE4D2` / `#F4EEDF`), editorial ink (`#24201C` / `#161310`), sepia accent (`#6B4423`), and double-rule borders (`#2C2722`).
- **Offline-Bundled Typography**: `Cinzel`, `Oswald`, `EB Garamond`, and `Playfair Display` (TTF fonts bundled in `app/src/main/res/font/`).
- **Vintage Print Photos**: Native `ColorMatrix` filter matching the blog's grayscale + contrast + sepia editorial look (toggleable in the menu or lightbox).

## Automatic Live Blogger Sync
- Fetches posts and static pages directly from Blogger's public JSON feeds (`/feeds/posts/default?alt=json` and `/feeds/pages/default?alt=json`) — no API key required.
- Whenever you publish a new post, add a label, or edit/add a page on Blogger, the app automatically picks it up:
  - On app launch / resume (if cache is older than 2 minutes)
  - Pull-to-refresh or "Sync Now" in the menu
  - Periodic background sync every 6 hours via `WorkManager` (with optional new-post notification)
- Works offline using local JSON caching and offline bookmarks.

## Build via GitHub Actions
Push to `main` (or trigger the **Build Android APK** workflow manually in the **Actions** tab) to assemble the debug APK and download it from the workflow artifacts.
