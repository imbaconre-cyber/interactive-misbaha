# Interactive 3D Misbaha & Customizable Dhikr Counter

A mobile-first, Android-ready interactive Misbaha (Tasbih) app with a 100-bead curved counter, rich dark Arabesque visuals, and customizable dhikr settings.

## Features

- **Top Dhikr Section**: Large Arabic dhikr, recommended repetition count, and virtue/merit (show/hide toggle).
- **100-Bead Curved Misbaha**: Canvas-rendered beads moving across an active marker.
  - Special beads: **#30, #60, #90** (larger faceted markers), **#100 Imam** (largest elongated bead with collar/tassel).
  - Tap/swipe/space increment, +1 feedback, optional sound and vibration.
- **Counter**: Circular progress (`current / target`), reset, manual +1, auto play/pause, adjustable speed.
- **19 Default Adhkars**: Preloaded from the provided tassabih content, including repetition and virtue text.
- **Dhikr Manager**: Select, add, edit, or delete custom adhkars.
- **Customization (persisted in localStorage)**:
  - Backgrounds: dark 3D Arabesque variants, orbital/space theme, solid dark color, custom image upload.
  - Materials: wood, agate, metal presets + custom bead/accent/tassel colors.
  - Target: dhikr default, 33, 99, 100, or custom.
  - Toggles: virtue, repetition, sound, vibration, transliteration/translation.
  - Languages: Arabic, English, French.
- **Android Wrapper**: Native Android WebView app for APK builds.

## Project Structure

```text
.
├── .github/workflows/android-release.yml   # Builds APK and publishes to GitHub Releases
├── app/
│   ├── src/main/
│   │   ├── AndroidManifest.xml
│   │   ├── java/com/misbaha/app/MainActivity.java
│   │   ├── assets/www/                     # Web app (HTML/CSS/JS)
│   │   └── res/                            # Android resources/icons/theme
│   └── build.gradle
├── build.gradle
├── settings.gradle
└── gradle.properties
```

## Build APK (GitHub Actions)

The workflow builds on push to `main/master` (and manual dispatch):

1. Sets up JDK 17 and Gradle.
2. Installs Android SDK components (`platforms;android-34`, `build-tools;34.0.0`).
3. Runs `gradle assembleDebug`.
4. Uploads `misbaha-debug.apk` as an artifact.
5. Publishes the APK to the `latest` GitHub Release.

- Actions: https://github.com/imbaconre-cyber/interactive-misbaha/actions
- Releases: https://github.com/imbaconre-cyber/interactive-misbaha/releases

## Install on Android (ADB)

After downloading the APK:

```bash
adb install -r misbaha-debug.apk
```

## Local Web Run

You can open `app/src/main/assets/www/index.html` in a browser for quick UI testing. For full mobile behavior, use Android Chrome or install the APK.

## Notes

- Fonts are loaded from Google Fonts when online; the app includes fallback fonts.
- User settings and custom dhikrs are stored in device/browser `localStorage`.
