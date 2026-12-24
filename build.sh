#!/bin/bash
set -e
BT="$ANDROID_HOME/build-tools/34.0.0"
AJ="$ANDROID_HOME/platforms/android-34/android.jar"
rm -rf build && mkdir -p build/classes build/gen
"$BT/aapt2" compile --dir app/src/main/res -o build/res.zip
"$BT/aapt2" link --min-sdk-version 24 --target-sdk-version 34 --version-code 1 --version-name 1.0 -o build/unsigned.apk -I "$AJ" --manifest app/src/main/AndroidManifest.xml --java build/gen build/res.zip
javac -source 17 -target 17 -cp "$AJ" -d build/classes $(find app/src/main/java build/gen -name "*.java")
"$BT/d8" --lib "$AJ" --output build build/classes/com/myhub/ageprofiler/*.class
cd build && zip -j unsigned.apk classes.dex && cd ..
"$BT/zipalign" -f 4 build/unsigned.apk build/aligned.apk
if [ ! -f debug.keystore ]; then keytool -genkeypair -keystore debug.keystore -alias androiddebugkey -keyalg RSA -keysize 2048 -validity 10000 -storepass android -keypass android -dname "CN=Android Debug,O=Android,C=US"; fi
"$BT/apksigner" sign --ks debug.keystore --ks-pass pass:android --key-pass pass:android --out AgeProfiler.apk build/aligned.apk
echo "Built AgeProfiler.apk"
