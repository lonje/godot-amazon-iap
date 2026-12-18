#!/bin/sh
set -eu
cd "$(dirname "$0")"
./gradlew --no-daemon -q :plugin:testReleaseUnitTest :plugin:assembleRelease
mkdir -p addons/amazon_iap/bin
cp plugin/build/outputs/aar/plugin-release.aar addons/amazon_iap/bin/amazon-iap.aar
