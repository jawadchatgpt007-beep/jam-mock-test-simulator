#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "$0")"
VER="${VERSION_NAME:-1.6.0}"
OUT_DIR="build"
IPA_NAME="JAM-Mock-Test-Simulator-v${VER}.ipa"

if ! command -v xcodegen >/dev/null 2>&1; then
  echo "Error: xcodegen is required (brew install xcodegen)" >&2
  exit 1
fi

echo "1) Syncing web & vendor assets into ios/JAMMock/www..."
mkdir -p JAMMock/www/vendor
cp ../index.html ../manifest.webmanifest ../sw.js ../icon-*.png JAMMock/www/
cp ../android/assets/www/vendor/*.js JAMMock/www/vendor/

echo "2) Generating Xcode project with XcodeGen..."
xcodegen generate --spec project.yml

echo "3) Building unsigned Release .app for iphoneos (arm64)..."
rm -rf "$OUT_DIR"
mkdir -p "$OUT_DIR/Payload"
xcodebuild \
  -project JAMMock.xcodeproj \
  -scheme JAMMock \
  -configuration Release \
  -sdk iphoneos \
  -derivedDataPath "$OUT_DIR/DerivedData" \
  ARCHS=arm64 \
  ONLY_ACTIVE_ARCH=NO \
  MARKETING_VERSION="$VER" \
  CODE_SIGNING_ALLOWED=NO \
  CODE_SIGNING_REQUIRED=NO \
  CODE_SIGN_IDENTITY="" \
  build

echo "4) Packaging Payload/JAMMock.app into $OUT_DIR/$IPA_NAME..."
cp -R "$OUT_DIR/DerivedData/Build/Products/Release-iphoneos/JAMMock.app" "$OUT_DIR/Payload/JAMMock.app"
(cd "$OUT_DIR" && zip -qr "$IPA_NAME" Payload)
echo "Done: ios/$OUT_DIR/$IPA_NAME"
