#!/bin/bash
# compile.sh -- build TN3270.jar and a macOS app bundle
# Run from the "src/" directory.

set -e   # stop on first error

# --- 1. Compile ----------------------------------------------------------------
# com/tn3270/**/*.java does NOT work on macOS Bash 3.2 (no globstar).
# find is portable across macOS, Linux, and Windows Git Bash.
find com/tn3270 -name '*.java' | xargs javac -d .

# --- 2. JAR -------------------------------------------------------------------
echo "Main-Class: com.tn3270.TN3270Emulator" > manifest.txt
jar cvfm TN3270.jar manifest.txt com

# --- 3. Stage jpackage input --------------------------------------------------
# jpackage-input/ holds only the files that belong inside the app bundle.
# Never use "--input ." -- that would embed all source files in the DMG.
cp TN3270.jar jpackage-input/

# --- 4. Package (macOS app-image, no Xcode CLT required) ----------------------
jpackage --name "Claude3270" \
  --input jpackage-input \
  --main-jar TN3270.jar \
  --main-class com.tn3270.TN3270Emulator \
  --type app-image \
  --icon jpackage-input/Claude3270.icns

echo ""
echo "Done. Claude3270.app produced in the current directory."
echo "To install: mv Claude3270.app /Applications/"
echo "To clear quarantine: xattr -cr /Applications/Claude3270.app"
echo ""
echo "To run directly without packaging: java -jar TN3270.jar"
echo ""
