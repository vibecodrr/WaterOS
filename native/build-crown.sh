#!/usr/bin/env bash
# Run from a synced, patched LineageOS 18.1 checkout with amazon-oss device sources.
set -eo pipefail
src=$(cd "$(dirname "$0")" && pwd)
product=device/amazon/crown/lineage_crown.mk
dest=vendor/water/home
test -f "$product" && grep -Eq '^PRODUCT_DEVICE *:= *crown[[:space:]]*$' "$product" || {
    echo "Missing LineageOS crown product in current directory" >&2
    exit 1
}
if [[ ${1:-} != --prepare-only ]]; then
    [[ $(uname -s) == Linux && -f build/envsetup.sh && -f vendor/lineage/config/common.mk ]] || {
        echo "A complete Linux LineageOS source checkout is required" >&2
        exit 1
    }
fi
mkdir -p "$dest"
for f in Android.bp WaterOS.apk water.mk water-home.xml; do
    test -s "$src/$f"
    if [[ -e $dest/$f ]]; then
        cmp -s "$src/$f" "$dest/$f" || { echo "Conflicting file $dest/$f" >&2; exit 1; }
    else
        cp "$src/$f" "$dest/$f"
    fi
done
include='$(call inherit-product, vendor/water/home/water.mk)'
if ! grep -Fxq "$include" "$product"; then
    printf '\n%s\n' "$include" >> "$product"
fi
if [[ ${1:-} == --prepare-only ]]; then exit 0; fi
source build/envsetup.sh
breakfast lineage_crown-userdebug
[[ $(get_build_var TARGET_DEVICE) == crown ]]
mka bacon
out=$(get_build_var PRODUCT_OUT)
test -s "$out/product/etc/preferred-apps/water-home.xml"
find "$out/product/app" -name WaterHome.apk -size +0c | grep .
test -s "$out/boot.img"
find "$out" -maxdepth 1 -name '*crown*.zip' -size +0c | grep .
