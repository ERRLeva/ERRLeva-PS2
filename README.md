# ERRLeva PS2

An experimental Android PlayStation 2 emulator project by ЛёваL.

## Current build: ERRLeva PS2 Lite 0.1.3

The repository currently contains an early Android frontend prototype. It includes:
- a PS2-style boot sequence and browser-first main menu;
- file pickers for game images and BIOS files, with a BIOS-dependent startup flow;
- a visual touch-controller preview;
- an honest status screen explaining that the emulator core is not yet integrated.

**This build does not emulate or launch PlayStation 2 games.** The controller is visual only. The browser-first startup is a UI simulation; selecting a BIOS or game image does not load it into an emulator.

## Android compatibility

The Lite prototype is configured with `minSdk 9` (Android 2.3.6). This is a compatibility target, not a guarantee that every device-specific file picker will work. Genuine PS2 emulation is not feasible on the Galaxy Y Duos / ARMv6 class of hardware.

## Build an APK

Every push to `main` and every manual workflow dispatch runs the GitHub Actions build.

1. Open the repository's **Actions** tab.
2. Select **Build ERRLeva PS2 APK**.
3. Open the latest successful run.
4. Download the `ERRLeva-PS2-debug` artifact.
5. Extract the ZIP; the APK is inside.

The debug APK is for testing and is not a Play Store release.

## Legal files

The app does not include Sony's proprietary BIOS, PlayStation firmware, or commercial game images. Only use files you are legally entitled to use.

## Roadmap

1. Build and test the Lite frontend.
2. Improve file selection and controller layout.
3. Create a separate modern Android edition.
4. Evaluate integration of a compatible open-source PS2 emulator core for supported ARM64 devices.
