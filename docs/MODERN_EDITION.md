# ERRLeva PS2 — Modern ARM64 Edition

## Target devices

- Samsung Galaxy S9 (Exynos 9810, Mali-G72, ARM64)
- Redmi Pad Pro (Snapdragon 7s Gen 2 / Adreno, ARM64)

The existing Lite prototype remains a separate legacy UI preview. It is not the real emulation build.

## First real-core build

The Modern build uses the upstream **ARMSX2** Android application and native PS2 core, built from source at the pinned commit:

- Repository: https://github.com/ARMSX2/ARMSX2
- Source commit: `b97f4f1e499da20c6a4e979a9340c26929ea7685`
- License: GPL-3.0
- Android build variant: `githubDebug`
- ABI: `arm64-v8a`
- Minimum Android version: Android 10 (API 29)
- Application ID: `com.leval.errlevaps2.modern`
- App label: `ERRLeva PS2 Modern`

The separate application ID allows the Modern app to coexist with the Lite app. The upstream Android frontend is retained for this first core-enabled build; it is not yet merged with the custom PS2-style browser/boot interface from the Lite prototype.

## Build

GitHub Actions workflow: `.github/workflows/modern-armsx2.yml`

It checks out the exact upstream source commit with submodules, installs the pinned Android NDK/CMake toolchains and Rust Android target, fetches shaderc dependencies, then builds the ARM64 APK. The workflow publishes the APK as the artifact `ERRLeva-PS2-Modern-0.2.0-arm64`.

The workflow is intentionally pinned to an upstream commit so a rebuild is reproducible. To update ARMSX2, review the upstream changes and update the commit in the workflow and this document together.

## Compatibility notes

- Both target devices are ARM64 and meet the Android 10+ software target.
- GPU backend support and game speed must still be tested separately on Mali-G72 and Adreno.
- Successful compilation does not guarantee that every game runs well on either device.
- A BIOS dump from a PlayStation 2 console is required. No BIOS or commercial game images are included.

## Product behavior and next integration stage

The first Modern APK is a real ARMSX2-based emulator build, but it uses the upstream frontend. The next stage is to adapt the Lite project's preferred startup flow and PS2-style browser UI around the real core, including the rule that a selected game waits in the browser until the user chooses its disc icon.

## Source and license

ARMSX2 is based on PCSX2 and is distributed under GPL-3.0. This project does not bundle proprietary Sony BIOS firmware or game images. The Modern build is built from the unmodified upstream source commit linked above; upstream copyright and license notices are retained in the APK. Any future source modifications or redistributed binaries must continue to satisfy GPL-3.0, including providing the corresponding source.
