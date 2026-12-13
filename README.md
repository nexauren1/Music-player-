# Nexauren Music Player

An offline-first Android music player built with **Kotlin**, **Jetpack Compose** and **AndroidX Media3**. Music stays on the device; an account is optional and is used for Premium entitlement.

## Version status

- **Production:** 1.9.5
- **Development candidate:** 1.9.6 (versionCode 32), on the `develop` branch
- **Android application ID:** `com.nexauren.musicplayer2`

The 1.9.6 candidate is under review and has not been published as a public release.

## Listening experience

- Local music library with search, recently added, recently played, favorites, most played and folder browsing
- Background playback through Media3, with notification and external media controls
- Mini-player and expanded Now Playing screen
- Editable playback queue: play any queued track, move tracks up/down, remove tracks, clear the queue and shuffle
- Local playlists: create, rename and delete collections, add/remove tracks, play all, shuffle or add to queue
- Shuffle and repeat modes
- Sleep timer, playback speed and pitch controls
- Equalizer, visualizer, ReplayGain and audio effects
- Album artwork and metadata tag editing
- Duplicate cleaner and media trimming tools
- Optional video library and picture-in-picture playback

## Personalization and account

- English and Portuguese interface
- Multiple color themes and background styles, including dark mode
- Optional Firebase account and PayPal-verified Premium entitlement
- Free 5-band equalizer and Premium 10-band mixer with additional sound effects
- In-app update checker with APK signature/hash verification

## Build

Open the repository in Android Studio and run the `:app:assembleDebug` or `:app:assembleRelease` Gradle task.

A signed production release requires the repository's release-signing secrets. PayPal client secrets must remain server-side and must never be placed in the Android app.
