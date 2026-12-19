# H Music · Kotlin for Android

**Project owner · [Henry Le](https://github.com/henryledsai)**

Open the app and play three original synth loops, or select one or more audio files from your device. The standalone player supports play, pause, seek and a looping queue. It pauses when the app leaves the foreground. Selected files stay in the current session. No account or cloud setup is needed for this mode.

## Build the standalone version

Open **MusicProKotlin** in Android Studio. Use JDK 17, Android SDK platform 35 and build tools 34.0.0. Install the SDK components through the Android Studio SDK Manager. The first build needs internet access to download dependencies.

```sh
cd MusicProKotlin
./gradlew :app:assembleDebug :app:testDebugUnitTest
```

On Windows use `gradlew.bat :app:assembleDebug :app:testDebugUnitTest` in that directory. The debug APK is at `app/build/outputs/apk/debug/app-debug.apk`. Run with Android Studio or install on a test device with `adb install -r app/build/outputs/apk/debug/app-debug.apk`.

Robolectric tests cover startup without Firebase, local queue navigation and account serialization. Check audio output on a device with headphones or speakers. Import a track, seek, pause, resume and switch to another app.

## Optional Firebase library

A separate, connected mode retains the original catalog, search, favorites, sign-in, feedback and streaming screens. To enable it, use your own isolated development project.

1. Create a Firebase project, register the Android app `com.pro.music`, enable Email/Password authentication and create a Realtime Database in locked mode.
2. In the database rules editor, publish [database.rules.json](database.rules.json). Import [demo-catalog.json](demo-catalog.json) into an **empty** database. It points to the same three sample clips in this repository.
3. Download your Android configuration after creating the database. Check that it includes a database URL. Put it at `MusicProKotlin/app/google-services.json` and keep it untracked. Never include service account files.
4. Rebuild, register a test account and check playback, search, favorites and sign-out. Without a configured database URL the app opens the standalone player. Remove the local configuration and clean the build to return to that mode.

Authenticated listeners can see the shared catalog, including pseudonymous favorite identifiers. Use test accounts and fictional feedback. The rules prevent clients from reading feedback. For production, isolate favorites per user, enforce quotas and review data retention. The optional cloud path requires separate integration testing.

The sample MP3 files are synthetic tones. No database backup, user feedback or Firebase project configuration is included.
