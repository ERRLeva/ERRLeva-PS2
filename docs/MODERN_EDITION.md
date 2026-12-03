# ERRLeva PS2 — Modern ARM64 Edition

## Target devices

- Samsung Galaxy S9 (Exynos 9810, Mali-G72, ARM64)
- Redmi Pad Pro (Snapdragon 7s Gen 2 / Adreno, ARM64)

The existing Lite prototype remains a separate legacy UI preview for older Android versions. It is not the real emulation build.

## Core strategy

Evaluate a maintained ARM64 PS2 core rather than writing an emulator from scratch. Primary candidate: ARMSX2 (GPL-3.0), with Ametrine as a reference Android frontend/integration example.

- ARMSX2 is a native ARM64 PCSX2-derived core.
- Ametrine is an Android frontend built around ARMSX2 and documents Android 10+ / arm64-v8a requirements.
- Do not bundle proprietary BIOS or commercial game images.
- Preserve upstream copyright and GPL-3.0 notices; publish corresponding source for modified distributed builds.

## Product behavior

1. Without a selected BIOS, START shows the simulated boot sequence and then the PS2-style There is no data screen, regardless of whether a game image was selected.
2. With BIOS and no game, boot to the PS2-style browser.
3. With BIOS and a game, boot to the same browser; the game does not auto-launch.
4. The user selects the inserted disc icon in the browser to launch the game through the real emulation core.

## Compatibility gates

- Confirm 64-bit ABI and Android version on each target.
- Check kernel memory page size against the selected native core build.
- Validate Vulkan/GPU backend on Mali-G72 and Adreno separately.
- Test known-good games on each device and record performance.
- Keep conservative graphics defaults and expose only supported renderer options.

A single universal ARM64 APK is preferred if native libraries and memory-page requirements support both devices. Otherwise publish clearly labeled compatible builds.

## Current status

This document records the target architecture and acceptance criteria. The current Lite APK still does not contain a PS2 emulation core. No BIOS or game data is bundled.
