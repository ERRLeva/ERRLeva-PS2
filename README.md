# ERRLeva-PS2

Experimental Android PS2 emulator project by ЛёваL.

## First build: ERRLeva PS2 Lite 0.1.0

This first APK is a working Android application shell intended to establish the build and installation pipeline. It includes:
- startup splash screen and app home screen;
- game image file picker;
- BIOS file picker;
- virtual controller preview with touch feedback;
- show/hide controller control;
- Android minimum API 9 (Android 2.3.6) target for the lightweight interface.

**Important:** this first build does not emulate PlayStation 2 games. A real PS2 emulator core is not integrated yet. The controller is a UI preview, and selecting an ISO/BIOS only records the selected file name/URI. The Lite app is not capable of PS2 emulation on Galaxy Y-class ARMv6 hardware.

## Build APK

Every push to `main` runs GitHub Actions. Open the repository's **Actions** tab, open the latest successful **Build Android APK** run, and download the `ERRLeva-PS2-Lite-debug` artifact. The artifact is a ZIP containing `app-debug.apk`.

## Legal

No Sony BIOS, proprietary PlayStation assets, or game images are included. Use only files you are legally entitled to use.
