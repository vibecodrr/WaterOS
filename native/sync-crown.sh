#!/usr/bin/env bash
set -eo pipefail
src=$(cd "$(dirname "$0")" && pwd)
[[ $(uname -sm) == "Linux x86_64" && $EUID != 0 ]] || {
    echo 'Use an unprivileged x86-64 Linux build account.' >&2
    exit 1
}
for tool in git git-lfs repo; do command -v "$tool" >/dev/null || exit 1; done
[[ -z $(find . -mindepth 1 -maxdepth 1 -print -quit) ]] || {
    echo 'Start in an empty directory outside the WaterOS checkout.' >&2
    exit 1
}
repo init -u https://github.com/LineageOS/android.git -b lineage-18.1 --depth=1
git clone --branch lineage-18.1 https://github.com/amazon-oss/local_manifests.git .repo/local_manifests
repo sync -c --no-clone-bundle --no-tags -j"${SYNC_JOBS:-4}"
./patches/apply.sh
bash "$src/build-crown.sh"
