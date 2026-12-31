# IR Remote M3E (`com.m3e.miremote`)

A fast, offline-first native Android universal IR remote inspired by **Mi Remote 7.1.5R** and redesigned in **Material 3 Expressive (ME3)** with Dynamic Color (Material You), shape-morphing buttons, and zero-lag background IR transmission.

## Features
- **Hardware IR Engine** (`ConsumerIrManager` on a dedicated non-blocking background worker thread for instant UI responsiveness):
  - **TV / AV protocols:** NEC, NECext, Samsung32, Sony SIRC (12/15/20-bit), Philips RC5 & RC6, Panasonic (Kaseikyo), JVC
  - **25 Offline AC protocols:** **15 Midea/Coolix variants** (`MIDEA48`, `MIDEA_RG10`, `0xB9`, `0xB7`, `0xA1`, LSB-first, 24-bit, single-frame, 9000µs, `COOLIX_M2`, `CARRIER64`, `TOSHIBA_AC`) + `GREE67_YAW`, `GREE67_YAN`, `LG28`, `SAMSUNG_AC`, `DAIKIN_AC`, `MITSUBISHI_AC`, `PANASONIC_AC`, `HAIER_AC`, `HITACHI_AC`, `WHIRLPOOL_AC`, `KELON_AC`, `AUX_AC`, and `AC_STD`
  - **Raw Pronto Hex (`0000 ...`) & Flipper Zero `.ir` file/text importer** (`type: parsed` and `type: raw`)
- **21 Categories · 827 Brand Entries:**
  - *Mi Remote categories:* TV, AC, Set-top Box, Smart Box, Fan, Air Purifier, Projector, DVD / Blu-ray, Speakers, A/V Receiver, Camera, LED / Light, Water Heater, IPTV / Sat
  - *Extra categories:* Robot Vacuum, Air Cooler, Room Heater, Smart Plug, PC Monitor, Gaming / HTPC, Custom Pronto
  - Add any unlisted brand directly from the search bar (`+ Add "<brand>"`)
- **Tailored Remote Panels** with small leading vector icons beside every feature:
  - Full **Midea / Smart AC** panel (`°C/°F`, `Auto/Cool/Dry/Fan/Heat`, Fan Speed, `V-Swing`, `H-Swing`, `Dir`, `Turbo`, `Eco`, `Sleep`, `Fresh`, `Clean`, `LED Off/On`, `Breeze`, `Quiet`, `Follow Me`, `Timer 0–24h`)
  - TV/STB/Projector (D-Pad, rockers, Guide/Info/Prev/Exit/Sub/Audio/Aspect/Sleep, Freeze/Keystone/Blank, R/G/Y/B, collapsible 123 numpad)
  - Fan/Cooler/Purifier, Media/AVR, Camera, 24-key RGB LED Strip, Water/Room Heater, Robot Vacuum, 4-ch Smart Plug, Custom Pronto builder
- **Organization & System:** Room filter chips, quick power buttons on cards, `Set 1/N` code-set switcher, Quick Settings Tile, JSON backup export, Mi Remote adaptive + monochrome themed launcher icon

## Build
```bash
chmod +x build.sh
./build.sh
```
Requires `aapt2`, `javac` (JDK 11+), `d8`, `apksigner`, and `android-34.jar` (no Gradle required). Output: `build/MiRemoteM3E.apk`.
