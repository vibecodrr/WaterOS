# WaterOS for Android 11

WaterOS.apk is a development-signed HOME application for ARM Android 11. It contains no boot image, kernel, recovery or hardware drivers. It cannot be installed as a Fire OS update. No Echo hardware test has been performed.

## On a compatible Android 11 system

Install the APK using Android's package installer. Select WaterOS under Settings → Apps & notifications → Default apps → Home app. Keep the previous launcher installed so you can switch back. The launcher runs locally without a browser or PC.

- Tap All apps for installed launchable activities. App compatibility depends on the Android build, CPU, available services and DRM support. No Play Store is bundled.
- Install Spotify separately and sign in. Tap Spotify to launch it, or hold the tile to search. Search depends on the installed Spotify app accepting its search URI.
- Tap Timer for a single 5, 10, 15 or 25 minute notification. A new timer replaces the previous one. Reboot clears the system alarm. Notification sound depends on Android settings.
- Tap Hey Water and allow microphone access. The first start copies the bundled model to app storage. Wait for Listening. Say the prefix and command in one utterance, e.g. “Hey Water, next song”.
- Supported phrases after “Hey Water” include “play music”, “pause music”, “next song”, “volume up”, “volume down”, “five minute timer”, “ten minute timer”, “fifteen minute timer”, “cancel timer” and “stop listening”. Media keys target the active Android player. Start a music session first.
- Tap Listening or the ongoing notification to stop. Voice is opt-in after a restart. It uses a foreground microphone service and keeps the CPU awake, which can increase power use. Recognition is local, with no audio recording saved by the app. This is constrained English speech recognition and can trigger accidentally. The app requests no network permission.

## Android 11 product integration

Place this directory at vendor/water/home in a working Android 11 source tree with a compatible device target. Include the following in that target's product makefile:

    $(call inherit-product, vendor/water/home/water.mk)

For the Echo Show 8 (2019), use the LineageOS 18.1 sources and required patches described at https://github.com/amazon-oss/local_manifests/tree/lineage-18.1 . From the root of that prepared Linux checkout, run `bash /path/to/native/build-crown.sh` to automate the inclusion above and request a crown userdebug build. The script modifies device/amazon/crown/lineage_crown.mk and copies four files into vendor/water/home. Use --prepare-only to skip compilation.

The product imports the APK with a development test key and supplies a preferred HOME activity for fresh Android users. The existing launcher remains available for fallback and Recents. Initial setup or a previously saved Home choice may take precedence. This integration has only passed a preparation test against the upstream product makefile. No full build, hardware boot, signing for distribution or installation test has been performed. Do not flash the APK or source files.

## Rebuilding the APK

Run build.ps1 using PowerShell 7.4+ on this PC. Dependencies are outside the project under %LOCALAPPDATA%/WaterBuild. The script uses an Android development key stored there with the default test password. To recreate the cache, unpack these archives into the indicated directories.

- Microsoft OpenJDK 17 Windows x64 into the cache root (jdk-17*).
- Google Android SDK platform-30_r03.zip and build-tools_r34-windows.zip into the cache root (android-11 and android-14 respectively).
- Maven Central com.alphacephei:vosk-android:0.3.47 AAR into vosk and net.java.dev.jna:jna:5.13.0 AAR into jna.
- https://alphacephei.com/vosk/models/vosk-model-small-en-us-0.15.zip into vosk, preserving its top directory.

Third-party components include Vosk and its small US English model (Apache 2.0), and JNA (Apache 2.0 option). See https://github.com/alphacep/vosk-api and https://github.com/java-native-access/jna for licensing and notices. Review third-party notices before redistribution.
