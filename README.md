# WaterOS

Experimental Android 11 home screen and LineageOS 18.1 integration for the 2019 Echo Show 8 (`crown`). No bootable ROM has been built or tested. The APK is for compatible Android systems. It cannot update Fire OS.

- [Native app and voice commands](native/README.md)
- [Development APK](native/WaterOS.apk)
- [Android product integration](native/build-crown.sh)
- [Earlier web prototype](index.html) and [lighting panel](WaterOS.html)

## Linux build

Use an isolated x86-64 Linux machine configured for Android 11 builds with Git, repo, Git LFS and the LineageOS build dependencies. Reserve several hundred GB of free space. No cloud resources are provisioned by this repository.

From an empty directory outside the WaterOS checkout, run `bash /path/to/WaterOS/native/sync-crown.sh`. This downloads upstream code and runs the [device maintainers' required patches](https://github.com/amazon-oss/local_manifests/tree/lineage-18.1) before compiling. Review those sources before running. Use a non-root build user. The branch references are mutable. For an already synced and patched checkout use `build-crown.sh` instead.

Inspect output in `out/target/product/crown/`. A successful compile alone does not establish bootability, hardware compatibility or a supported installation path. No flashing steps are automated.
