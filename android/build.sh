#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
SDK="${ANDROID_HOME:-/opt/android-sdk}"
BUILD_TOOLS="$SDK/build-tools/35.0.0"
ANDROID_JAR="$SDK/platforms/android-35/android.jar"
OUT="$SCRIPT_DIR/build"
KEYSTORE="${KEYSTORE_PATH:-$HOME/.jammock-release.keystore}"
KEY_ALIAS="${KEY_ALIAS:-jammock}"
KEY_PASS="${KEY_PASS:-jammock2026}"
VERSION_NAME="${VERSION_NAME:-1.0.0}"
APK_NAME="JAM-Mock-Test-Simulator-v${VERSION_NAME}.apk"

rm -rf "$OUT"
mkdir -p "$OUT/compiled_res" "$OUT/gen" "$OUT/classes" "$OUT/dex"

# Refresh web assets from repo root
cp "$SCRIPT_DIR/../index.html" \
   "$SCRIPT_DIR/../manifest.webmanifest" \
   "$SCRIPT_DIR/../sw.js" \
   "$SCRIPT_DIR"/../icon-*.png \
   "$SCRIPT_DIR/assets/www/"

echo "1) Compiling resources with aapt2..."
"$BUILD_TOOLS/aapt2" compile --dir "$SCRIPT_DIR/res" -o "$OUT/compiled_res.zip"

echo "2) Linking resources and assets..."
"$BUILD_TOOLS/aapt2" link \
  -o "$OUT/unsigned.apk" \
  -I "$ANDROID_JAR" \
  --manifest "$SCRIPT_DIR/AndroidManifest.xml" \
  -A "$SCRIPT_DIR/assets" \
  --java "$OUT/gen" \
  "$OUT/compiled_res.zip" \
  --auto-add-overlay

echo "3) Compiling Java sources..."
find "$SCRIPT_DIR/src" "$OUT/gen" -name "*.java" > "$OUT/sources.txt"
javac --release 11 -cp "$ANDROID_JAR" -d "$OUT/classes" @"$OUT/sources.txt"

echo "4) Converting bytecode to DEX with d8..."
find "$OUT/classes" -name "*.class" > "$OUT/classes.txt"
"$BUILD_TOOLS/d8" --lib "$ANDROID_JAR" --min-api 24 --output "$OUT/dex" @"$OUT/classes.txt"

echo "5) Adding classes.dex to APK..."
(cd "$OUT/dex" && zip -u "$OUT/unsigned.apk" classes.dex)

echo "6) Aligning APK..."
"$BUILD_TOOLS/zipalign" -f -p 4 "$OUT/unsigned.apk" "$OUT/aligned.apk"

if [ ! -f "$KEYSTORE" ]; then
  echo "Generating signing keystore at $KEYSTORE..."
  keytool -genkeypair -v \
    -keystore "$KEYSTORE" \
    -alias "$KEY_ALIAS" \
    -keyalg RSA -keysize 2048 -validity 10000 \
    -storepass "$KEY_PASS" -keypass "$KEY_PASS" \
    -dname "CN=JAM Mock Test Simulator, O=JAM Mock, C=IN"
fi

echo "7) Signing APK..."
"$BUILD_TOOLS/apksigner" sign \
  --ks "$KEYSTORE" \
  --ks-key-alias "$KEY_ALIAS" \
  --ks-pass "pass:$KEY_PASS" \
  --key-pass "pass:$KEY_PASS" \
  --out "$OUT/$APK_NAME" \
  "$OUT/aligned.apk"

echo "8) Verifying APK signature..."
"$BUILD_TOOLS/apksigner" verify --verbose "$OUT/$APK_NAME" | head -12

ls -lh "$OUT/$APK_NAME"
echo "Done: $OUT/$APK_NAME"
