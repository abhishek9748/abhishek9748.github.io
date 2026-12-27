# EarScroll

EarScroll is an Android app for hands-free vertical scrolling in manga/manhwa readers using Bluetooth earbud media buttons.

## Requirements
- Android 8.0 (API 26) or newer.
- Earbuds that expose media-button events to Android.
- Enable **EarScroll swipe control** in Android Accessibility settings.

## Controls
- Next track: scroll down one swipe.
- Previous track: scroll up one swipe.
- Play/Pause: toggle repeated auto-scroll.

Settings include swipe length (10–90%, default 60%), swipe duration (100–800 ms), auto-scroll interval (500–5000 ms), reverse direction, and vibration.

## Install/build without a computer (GitHub Actions)
1. Create a GitHub repository from this project (upload the ZIP contents, not the ZIP itself).
2. Open the repository's **Actions** tab and run **Build EarScroll APK** (or push to `main`).
3. Open the completed workflow run, scroll to **Artifacts**, and download `EarScroll-debug-apk`.
4. Extract the artifact ZIP on your phone and install `app-debug.apk`. Android may ask you to allow installs from your browser/file manager.
5. Open EarScroll, enable **Swipe accessibility**, then tap **Start EarScroll**.

This workflow builds a debug APK for personal testing. A release-signed APK requires a signing key.

## Notes / limitations
- EarScroll does not need to draw a floating overlay. Android's AccessibilityService dispatches swipe gestures over the currently open app.
- Earbud gesture mapping varies by manufacturer. The app receives standard Android media keys; it cannot detect a physical tap if the earbuds do not send a media-button event.
- Keep the EarScroll foreground notification active while reading. Battery optimization on some phone brands may stop background services.
- The app uses no third-party runtime libraries.
