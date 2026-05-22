# Code Talker

Android app implementing multiple historical/classical cipher systems with camera and audio signal detection.

## What it does

- **Morse code**: text ↔ Morse encode/decode (`MorseCodec`)
- **Enigma machine**: WWII-accurate 3-rotor simulation with plugboard and Reflector B (`EnigmaMachine`, `Rotor`)
- **Light detection**: CameraX analyzer detects Morse light pulses via luminosity threshold (`MorseLightAnalyzer`)
- **Audio detection**: Goertzel algorithm detects Morse tones from microphone input (`MorseAudioProcessor`)
- **Key management**: AES-GCM encryption via Android Keystore (`KeyManager`)
- **Wire protocol**: `CommunicationHeader` wraps messages as `CT1|CIPHER|metadata|payload` — supports MORSE, ENIGMA, CAESAR, REPLACEMENT (last two not yet implemented)

## Architecture

MVVM + Hilt DI, single `MainActivity`, Jetpack Compose UI.

```
app/src/main/java/com/codetalker/
├── logic/
│   ├── morse/          MorseCodec
│   ├── enigma/         EnigmaMachine, Rotor
│   └── common/         CommunicationHeader
├── audio/              MorseAudioProcessor
├── vision/             MorseLightAnalyzer
├── security/           KeyManager
├── ui/                 MainScreen, MainViewModel
├── di/                 AppModule (Hilt)
├── CodeTalkerApp.kt
└── MainActivity.kt
```

`MainViewModel` currently only wires Morse encode/decode. Enigma, audio, vision, and full protocol are implemented but not yet connected to the UI.

## Build & Test

The project has no `gradlew` wrapper committed. Use Gradle 8.8 with Java 21:

```bash
JAVA_HOME=/usr/lib/jvm/java-21-openjdk \
ANDROID_HOME=~/Android/Sdk \
~/.sdkman/candidates/gradle/8.8/bin/gradle test

# Debug APK
JAVA_HOME=/usr/lib/jvm/java-21-openjdk \
ANDROID_HOME=~/Android/Sdk \
~/.sdkman/candidates/gradle/8.8/bin/gradle assembleDebug
```

- `compileSdk 34`, `minSdk 26`, JVM 17, Kotlin + Compose
- Permissions required: `CAMERA`, `RECORD_AUDIO`
- Gradle 9.x is incompatible with AGP 8.2.2 — always use Gradle 8.8
- System JDK is Java 25; use `java-21-openjdk` for Kotlin 1.9.22 compatibility

## In-progress / TODO

- Wire `EnigmaMachine` into `MainViewModel` and `MainScreen`
- Implement CAESAR and REPLACEMENT ciphers (stubs exist in `CommunicationHeader.CipherType`)
- Connect `MorseLightAnalyzer` and `MorseAudioProcessor` to the UI for live signal decoding
