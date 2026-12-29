#!/bin/bash
# Builds: Love-Calculator.apk (debug-signed, installs over previous debug APK)
#         Love-Calculator.aab (release-signed with love-calculator-release.keystore)
set -e
cd "$(dirname "$0")"
export JAVA_HOME="$PWD/tools/jdk"
export PATH="$JAVA_HOME/bin:$PATH"
BT="$PWD/tools/sdk/build-tools/35.0.0"
AJAR="$PWD/tools/sdk/platforms/android-35/android.jar"
OUT="$HOME/workspace/your_files/love-calculator"
mkdir -p "$OUT" build/classes build/dex build/proto build/module

# 1. Compile + dex
rm -rf build/classes build/dex build/proto build/module
mkdir -p build/classes build/dex build/proto build/module
javac -encoding UTF-8 -source 8 -target 8 -bootclasspath "$AJAR" -d build/classes \
  src/com/karan/lovecalculator/*.java
"$BT/d8" --lib "$AJAR" --min-api 24 --output build/dex \
  build/classes/com/karan/lovecalculator/*.class

# 2. Compile resources
"$BT/aapt2" compile --dir res -o build/compiled_res.zip

# 3. APK (normal format)
"$BT/aapt2" link -o build/unsigned.apk -I "$AJAR" \
  --manifest AndroidManifest.xml --min-sdk-version 24 --target-sdk-version 35 \
  build/compiled_res.zip
(cd build/dex && zip -q ../unsigned.apk classes.dex)
"$BT/zipalign" -f 4 build/unsigned.apk build/aligned.apk
if [ ! -f debug.keystore ]; then
  keytool -genkeypair -keystore debug.keystore -storepass android -keypass android \
    -alias androiddebugkey -keyalg RSA -keysize 2048 -validity 10000 \
    -dname "CN=Android Debug,O=Android,C=NP"
fi
"$BT/apksigner" sign --ks debug.keystore --ks-pass pass:android --key-pass pass:android \
  --out Love-Calculator.apk build/aligned.apk
cp Love-Calculator.apk "$OUT/Love-Calculator.apk"

# 4. AAB: proto-format link, restructure into base module zip
"$BT/aapt2" link --proto-format -o build/proto.apk -I "$AJAR" \
  --manifest AndroidManifest.xml --min-sdk-version 24 --target-sdk-version 35 \
  build/compiled_res.zip
(cd build/proto && unzip -q -o ../proto.apk)
mkdir -p build/module/manifest build/module/dex
cp build/proto/AndroidManifest.xml build/module/manifest/AndroidManifest.xml
cp build/proto/resources.pb build/module/resources.pb
cp -r build/proto/res build/module/res
cp build/dex/classes.dex build/module/dex/classes.dex
(cd build/module && zip -q -r ../base.zip manifest dex res resources.pb)

java -jar bundletool.jar build-bundle --modules=build/base.zip \
  --output=build/Love-Calculator-unsigned.aab --overwrite

# 5. Sign AAB with release keystore (password read from local file, never printed)
PASS=$(grep '^storepass=' keystore-credentials.txt | cut -d= -f2-)
cp build/Love-Calculator-unsigned.aab Love-Calculator.aab
jarsigner -keystore love-calculator-release.keystore -storepass "$PASS" -keypass "$PASS" \
  -sigalg SHA256withRSA -digestalg SHA-256 Love-Calculator.aab love-calculator >/dev/null
unset PASS
cp Love-Calculator.aab "$OUT/Love-Calculator.aab"

# 6. Verify
echo "== APK =="
"$BT/apksigner" verify Love-Calculator.apk && echo "apksigner verify: OK"
"$BT/aapt2" dump badging Love-Calculator.apk | head -6
echo "== AAB validate =="
java -jar bundletool.jar validate --bundle=Love-Calculator.aab && echo "bundletool validate: OK"
PASS=$(grep '^storepass=' keystore-credentials.txt | cut -d= -f2-)
jarsigner -verify -keystore love-calculator-release.keystore -storepass "$PASS" Love-Calculator.aab | head -3
unset PASS
echo "== AAB contents =="
unzip -l Love-Calculator.aab
ls -lh Love-Calculator.apk Love-Calculator.aab "$OUT/Love-Calculator.apk" "$OUT/Love-Calculator.aab"
