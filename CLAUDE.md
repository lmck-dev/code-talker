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

## Language System

Languages are registered in `LanguageRegistry` and fall into four tiers:

| Tier | Type | Examples |
|------|------|---------|
| 0 | Plain Text | English (pivot language) |
| 1 | Character encoding | Morse, Braille, NATO, Caesar, Replacement |
| 2 | Vocabulary | Thieves' Cant, Klingon, Sindarin, Dothraki, High Valyrian (dictionary-backed) |
| 3 | Cipher | Enigma |

Cross-language translation (e.g. Klingon → Thieves' Cant) pivots through English automatically.

### Adding a new language

1. For character-level: add a codec class in `logic/character/`, register a `CharacterLanguage` entry in `LanguageRegistry`
2. For vocabulary: add a JSON file to `app/src/main/assets/languages/` and register a `VocabularyLanguage` entry

Dictionary JSON format:
```json
{
  "meta": { "name": "My Language", "tier": 2, "direction": "both" },
  "entries": { "english_word": "translated_word" }
}
```

### Included dictionaries

| File | Language | Entries | Source |
|------|----------|---------|--------|
| `thieves_cant.json` | Thieves' Cant | ~120 | Historical + D&D vocabulary |
| `klingon_en.json` | Klingon | 1,306 | warkruid/anki-klingon (GPL-3.0, KLI) |
| `sindarin_en.json` | Sindarin | 1,293 | Omikhleia/sindict (CC BY-NC-SA 2.0) |
| `dothraki_en.json` | Dothraki | ~130 | Curated from Peterson/dothraki.org |
| `high_valyrian_en.json` | High Valyrian | ~100 | Curated from Peterson/Duolingo |

### Translation pipeline

`TranslationEngine` → dictionary lookup → `Translator` (gap-fill for misses)

The `Translator` interface is the LLM seam:
- **Now**: `OfflineTranslator` — returns `[word]` stubs for unknowns
- **Phase C**: `ClaudeTranslator` — Claude Haiku API fills gaps and reconstructs grammar
- **Phase D**: `LocalLlmTranslator` — on-device model, no API changes needed

## Roadmap

- **Phase C**: Claude Haiku API integration — gap-filling + grammar reconstruction
- **Phase D**: Local LLM (MediaPipe Gemma 2B) to replace API call
- **Deferred**: Live detection — camera Morse flash (`MorseLightAnalyzer`) + audio tone (`MorseAudioProcessor`)
