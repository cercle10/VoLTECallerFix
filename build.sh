#!/usr/bin/env bash
# Construit VoLTECallerFix.apk sans SDK Android complet.
# Prérequis : JDK 11+, python3 avec pyaxml et lxml (pip install pyaxml lxml),
# et dx.jar (fourni par dex2jar : https://github.com/pxb1988/dex2jar/releases, lib/dx-*.jar).
#   DX_JAR=/chemin/vers/dx-30.0.2.jar ./build.sh
set -euo pipefail
cd "$(dirname "$0")"
: "${DX_JAR:?Définir DX_JAR vers dx-30.0.2.jar (dex2jar/lib)}"
KEYSTORE="${KEYSTORE:-signing.p12}"
STOREPASS="${STOREPASS:-voltefix}"
OUT=build; rm -rf "$OUT"; mkdir -p "$OUT/stubs" "$OUT/classes" "$OUT/test"

echo "== Compilation"
javac --release 8 -nowarn -d "$OUT/stubs" $(find stubs -name '*.java')
javac --release 8 -nowarn -cp "$OUT/stubs" -d "$OUT/classes" $(find app/src -name '*.java')

echo "== Tests"
javac -cp "$OUT/classes" -d "$OUT/test" test/Test.java
java -cp "$OUT/classes:$OUT/test" Test

echo "== Dex"
java -cp "$DX_JAR" com.android.dx.command.Main --dex --min-sdk-version=26 \
     --output="$OUT/classes.dex" "$OUT/classes"

echo "== Manifeste binaire + APK"
python3 - "$OUT" <<'PY'
import sys, zipfile, pyaxml
from lxml import etree
out = sys.argv[1]
ax = pyaxml.AXML(); ax.from_xml(etree.parse("app/AndroidManifest.xml").getroot()); ax.compute()
open(f"{out}/AndroidManifest.xml", "wb").write(ax.pack())
with zipfile.ZipFile(f"{out}/VoLTECallerFix.apk", "w", zipfile.ZIP_DEFLATED) as z:
    z.write(f"{out}/AndroidManifest.xml", "AndroidManifest.xml")
    z.write(f"{out}/classes.dex", "classes.dex")
    z.write("app/assets/xposed_init", "assets/xposed_init")
PY

echo "== Signature (v1)"
if [ ! -f "$KEYSTORE" ]; then
  keytool -genkeypair -keystore "$KEYSTORE" -storetype PKCS12 -storepass "$STOREPASS" \
    -keypass "$STOREPASS" -alias voltefix -keyalg RSA -keysize 2048 -validity 10000 \
    -dname "CN=VoLTE Caller ID Fix"
fi
jarsigner -keystore "$KEYSTORE" -storetype PKCS12 -storepass "$STOREPASS" \
  -sigalg SHA256withRSA -digestalg SHA-256 "$OUT/VoLTECallerFix.apk" voltefix
echo "OK -> $OUT/VoLTECallerFix.apk"
