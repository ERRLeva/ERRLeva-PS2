# Play! HLE proof of concept

## Why this backend is being evaluated

The official Play! project states in its README that it uses a built-in high-level emulation BIOS. An external PS2 BIOS file is therefore not required or supported. This makes Play! a candidate for an optional BIOS-free backend in ERRLeva PS2.

Upstream source: https://github.com/jpd002/Play-

## What this branch does

The workflow `.github/workflows/play-hle-poc.yml` checks out the Play! source with its required Git submodules, installs the Android SDK/NDK toolchain, builds the upstream Android app, and publishes a test APK as a GitHub Actions artifact.

This is a build-and-device-test proof of concept only. It does **not** yet integrate Play!'s core into the ERRLeva PS2 frontend, reproduce the authentic PS2 browser, or prove that a particular game runs on the Redmi Pad Pro. Those steps depend on a successful build and real-device testing.

## Target

- Android ARM64 devices, including the Redmi Pad Pro.
- Upstream Android project declares minSdk 21 and includes arm64-v8a support.
- The build uses the upstream Gradle/CMake Android project and its submodules.

## Licensing

The Play! repository uses the BSD 2-Clause license. Its copyright and license notices must be retained in source and binary redistributions. This proof of concept builds upstream Play! rather than copying its implementation into the existing ARMSX2 app.

## Test plan after CI succeeds

1. Install the APK on the Redmi Pad Pro.
2. Confirm it launches without asking for a PS2 BIOS.
3. Confirm a legally owned game image can be added and launched.
4. Record game compatibility and performance separately from the fact that the app starts.
5. Only then plan the actual Play! core integration and ERRLeva UI work.

A successful CI build alone is not proof of device compatibility or successful game emulation.
