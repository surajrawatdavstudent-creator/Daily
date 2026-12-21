#!/usr/bin/env bash
set -eu
cd "$(dirname "$0")"
sdk="${ANDROID_HOME:-$HOME/Android/Sdk}"
export PATH="${BUILD_TOOLS:-$sdk/build-tools/34.0.0}:$PATH"
platform="${ANDROID_JAR:-$sdk/platforms/android-34/android.jar}"
work=$(mktemp -d)
trap 'rm -rf "$work"' EXIT
mkdir -p build "$work/classes"
if [[ -n "${ECJ_JAR:-}" ]]; then
  java -jar "$ECJ_JAR" -8 -proc:none -classpath "$platform" -d "$work/classes" Main.java MonthData.java Plan.java PlanTest.java
else
  javac --release 8 -classpath "$platform" -d "$work/classes" Main.java MonthData.java Plan.java PlanTest.java
fi
java -ea -cp "$work/classes" local.daybook.planner.PlanTest
d8 --lib "$platform" --min-api 26 --output "$work" "$work"/classes/local/daybook/planner/{Main*,MonthData*,Plan}.class
aapt package -f -M AndroidManifest.xml -S res -I "$platform" -F "$work/base.apk"
(cd "$work" && zip -q base.apk classes.dex)
zipalign -f 4 "$work/base.apk" "$work/aligned.apk"
key=build/debug.jks
if [[ ! -f "$key" ]]; then
  keytool -genkeypair -keystore "$key" -storepass android -keypass android -alias debug -keyalg RSA -validity 3650 -dname CN=Debug
fi
apksigner sign --ks "$key" --ks-pass pass:android --out build/Daybook-debug.apk "$work/aligned.apk"
apksigner verify build/Daybook-debug.apk
