# Misbaha - Native Android Dhikr Counter

A native Android APK built with **Material UI** (Material Components). No WebView — this is a real native Android app.

## Features

- **Material Design UI**: MaterialToolbar, MaterialCardView, MaterialButton, MaterialCheckBox, MaterialSeekBar
- **Custom Misbaha View**: Canvas-drawn vertical curved beads with special beads at #30, #60, #90 and elongated Imam bead #100 with tassel
- **Counter**: Circular progress counter with current/target and percentage
- **Controls**: Big "+" count button, reset, auto play/pause, bead drag (tap to increment)
- **Audio**: Short tone per bead; place real MP3 recitations in `app/src/main/assets/audio/d1.mp3`...`d19.mp3`
- **Haptics**: Vibration on each bead, distinct patterns at milestones (30/60/90/100)
- **19 Default Adhkars**: Preloaded with repetition counts, virtues, transliteration, and translation
- **Settings**: Sound/vibration toggles, voice recitation toggle, auto speed, background & material selection
- **Persistence**: Counter and settings saved in SharedPreferences

## Build APK (GitHub Actions)

The workflow builds on push to `main/master` and on manual dispatch:

1. Sets up JDK 17 and Gradle
2. Installs Android SDK components
3. Runs `gradle assembleDebug`
4. Publishes `misbaha-debug.apk` to the `latest` GitHub Release

- Actions: https://github.com/imbaconre-cyber/interactive-misbaha/actions
- Releases: https://github.com/imbaconre-cyber/interactive-misbaha/releases

## Install via ADB

```bash
adb install -r misbaha-debug.apk
```

## Project Structure

```
app/
  src/main/
    java/com/misbaha/app/
      MainActivity.java      # Main screen with Material UI
      MisbahaView.java       # Custom Canvas bead view
      Dhikr.java             # Data model
      AudioHelper.java       # SoundPool playback
      SettingsActivity.java  # Material settings screen
    res/layout/
      activity_main.xml
      activity_settings.xml
    res/values/
      strings.xml, colors.xml, themes.xml, attrs.xml
    res/drawable/
      ic_launcher_foreground.xml
    res/mipmap-anydpi-v26/
      ic_launcher.xml, ic_launcher_round.xml
    assets/audio/
      (place MP3 recitations here)
```
