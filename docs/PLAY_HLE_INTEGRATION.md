# ERRLeva PS2 with the Play! HLE engine

This branch integrates the Play! Android emulator engine into the ERRLeva PS2 application build. It does not distribute or install the upstream Play! launcher as a separate application.

## Application identity and frontend

- Android application ID: `com.leval.errlevaps2`
- Launcher label: `ERRLeva PS2`
- Launcher icon: the existing ERRLeva PS2 icon from this repository
- Launcher screen: `patches/play-hle/MainActivity.java`, replacing the upstream Play! game-library launcher
- Boot video, setup screen, disc picker, browser and no-data screen remain in the ERRLeva frontend.

## Engine integration

The build checks out the upstream Play! source and builds its Android native engine and supporting Java runtime classes into the ERRLeva APK. The ERRLeva frontend initializes the Play! native VM through `NativeInterop`, then calls `VirtualMachineManager.launchGame` only after the user taps the disc icon in the ERRLeva browser.

Play! provides its own HLE BIOS implementation; no external PS2 BIOS file is bundled or requested. A successful APK build does not prove that every game is compatible or that the app runs correctly on every device. The first device test target is the Redmi Pad Pro (ARM64).

## Licensing

The Play! source is licensed under BSD 2-Clause. The build includes the upstream Play! license notice in the APK assets. The Play! engine and its required native/runtime components are retained; the upstream launcher screen is replaced by ERRLeva's own frontend.

## Important limitations of this first integration

- The browser and memory-card presentation are ERRLeva frontend screens, not Sony firmware.
- The Play! engine's in-game renderer and virtual controller components are used for actual gameplay.
- HLE BIOS does not mean all firmware functions or all commercial games are guaranteed to work.
- Use only disc images that you are legally entitled to use.
