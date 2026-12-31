# IR Remote M3E (Kotlin + Jetpack Compose)

A Material 3 Expressive universal hardware IR remote inspired by **Mi Remote**, rewritten in **Kotlin + Jetpack Compose + Material 3** (v2.0.0).

> Looking for the ultra-lightweight original Java Views version (~213 KB)? Check out the [`java-legacy`](../../tree/java-legacy) branch and release `v1.3.1`.

## Highlights
- **0 ms UI Latency**: All `ConsumerIrManager.transmit()` calls execute on a dedicated high-priority background thread (`IR-TX`), backed by an in-memory cache and async JSON persistence.
- **Silent & clean feedback**: No noisy toast popups on every button press — a subtle pulsing IR LED dot confirms transmission.
- **21 Categories & 800+ Worldwide Brands**: TV, AC, Set-top Box, Smart Box, Fan, Air Purifier, Projector, DVD/Blu-ray, Speakers, A/V Receiver, Camera, LED/Light, Water Heater, IPTV/Sat — plus 7 extra categories (Robot Vacuum, Air Cooler, Room Heater, Smart Plug, PC Monitor, Gaming/HTPC, Custom Pronto/Flipper `.ir`).
- **25 Offline AC Protocols (15 Midea/Coolix configs)**: `MIDEA48`, `MIDEA_RG10`, `MIDEA48_B9`, `MIDEA48_B7`, `MIDEA48_A1`, `MIDEA48_LSB`, `MIDEA24`, `MIDEA48_1X`, `MIDEA48_9000`, `COOLIX_M2`, `CARRIER64`, `TOSHIBA_AC`, `GREE67_YAW`, `GREE67_YAN`, `LG28`, `SAMSUNG_AC`, `DAIKIN_AC`, `MITSUBISHI_AC`, `PANASONIC_AC`, `HAIER_AC`, `HITACHI_AC`, `WHIRLPOOL_AC`, `KELON_AC`, `AUX_AC`, and `AC_STD`.
- **Small leading icons beside every feature button** using official `Icons.Rounded.*` vectors.
- **Flipper Zero `.ir` importer** (`parsed` and `RAW` waveforms) + custom Pronto Hex builder.
- **Adaptive Icon**: Matches Mi Remote including the monochrome themed icon.

## Build
Built automatically via GitHub Actions (`.github/workflows/build-apk.yml`) with JDK 17, Gradle 8.10.2, AGP 8.7.3, Kotlin 2.0.21, and R8 resource shrinking.
