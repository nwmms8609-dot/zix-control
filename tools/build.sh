#!/bin/sh
# usage: sh tools/build.sh <app-dir> <output.apk>
# needs: ANDROID_JAR, AAPT2, D8, ZIPALIGN, APKSIGNER, KEYSTORE env vars
set -e
APP="$1"; OUT="$2"; WORK="$(mktemp -d)"
mkdir -p "$WORK/obj"
javac -nowarn -encoding utf8 -source 8 -target 8 -bootclasspath "$ANDROID_JAR" -d "$WORK/obj" "$APP"/src/*/*.java
"$D8" --min-api 24 --output "$WORK" $(find "$WORK/obj" -name '*.class')
"$AAPT2" compile --dir "$APP/res" -o "$WORK/res.zip"
"$AAPT2" link -I "$ANDROID_JAR" --manifest "$APP/AndroidManifest.xml" \
  --min-sdk-version 24 --target-sdk-version 34 -o "$WORK/u.apk" "$WORK/res.zip"
(cd "$WORK" && zip -q u.apk classes.dex)
"$ZIPALIGN" -f 4 "$WORK/u.apk" "$WORK/al.apk"
"$APKSIGNER" sign --ks "$KEYSTORE" --ks-pass pass:android --out "$OUT" "$WORK/al.apk"
ls -l "$OUT"
