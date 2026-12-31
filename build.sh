#!/data/user/0/com.agy/files/usr/bin/bash
set -euo pipefail

export PATH="/data/user/0/com.agy/files/usr/bin:/data/user/0/com.agy/files/usr/lib/jvm/java-17-openjdk/bin:$PATH"
export JAVA_HOME="/data/user/0/com.agy/files/usr/lib/jvm/java-17-openjdk"
PROJ="$(cd "$(dirname "$0")" && pwd)"
ANDROID_JAR="/data/user/0/com.agy/files/.gemini/antigravity-app/scratch/edgem3-local/libs/android-34.jar"
BUILD="$PROJ/build"
KEYSTORE="$PROJ/debug.jks"

rm -rf "$BUILD/gen" "$BUILD/obj" "$BUILD/dex" "$BUILD/res.zip" "$BUILD/unsigned.apk" "$BUILD/aligned.apk" "$BUILD/MiRemoteM3E.apk"
mkdir -p "$BUILD/gen" "$BUILD/obj" "$BUILD/dex"

echo "[1/5] Compiling resources with aapt2..."
aapt2 compile --dir "$PROJ/res" -o "$BUILD/res.zip"
aapt2 link \
    -o "$BUILD/unsigned.apk" \
    -I "$ANDROID_JAR" \
    --manifest "$PROJ/AndroidManifest.xml" \
    --java "$BUILD/gen" \
    -A "$PROJ/assets" \
    --auto-add-overlay \
    "$BUILD/res.zip"

echo "[2/5] Compiling Java sources with javac..."
find "$PROJ/src" "$BUILD/gen" -name "*.java" > "$BUILD/sources.txt"
javac -source 11 -target 11 \
    -Xlint:-options -Xlint:-deprecation \
    -cp "$ANDROID_JAR" \
    -d "$BUILD/obj" \
    @"$BUILD/sources.txt"

echo "[3/5] Converting bytecode to DEX with d8..."
find "$BUILD/obj" -name "*.class" > "$BUILD/classes.txt"
d8 --lib "$ANDROID_JAR" --min-api 29 --output "$BUILD/dex" $(cat "$BUILD/classes.txt")

echo "[4/5] Packaging DEX into APK..."
cp "$BUILD/unsigned.apk" "$BUILD/aligned.apk"
python3 - "$BUILD/aligned.apk" "$BUILD/dex/classes.dex" <<'PY'
import sys, zipfile
apk_path, dex_path = sys.argv[1], sys.argv[2]
with zipfile.ZipFile(apk_path, "a", compression=zipfile.ZIP_STORED) as z:
    z.write(dex_path, "classes.dex")
PY

echo "[5/5] Signing APK with apksigner..."
if [ ! -f "$KEYSTORE" ]; then
    keytool -genkeypair -v \
        -keystore "$KEYSTORE" \
        -alias miremote \
        -keyalg RSA -keysize 2048 -validity 10000 \
        -storepass android -keypass android \
        -dname "CN=MiRemoteM3E,O=Local,C=US" >/dev/null 2>&1
fi
apksigner sign \
    --ks "$KEYSTORE" \
    --ks-key-alias miremote \
    --ks-pass pass:android \
    --key-pass pass:android \
    --v1-signing-enabled true \
    --v2-signing-enabled true \
    --v3-signing-enabled true \
    --out "$BUILD/MiRemoteM3E.apk" \
    "$BUILD/aligned.apk"

apksigner verify "$BUILD/MiRemoteM3E.apk"
ls -lh "$BUILD/MiRemoteM3E.apk"
echo "BUILD SUCCESS: $BUILD/MiRemoteM3E.apk"
