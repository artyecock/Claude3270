#!/bin/bash
# compile.sh -- build TN3270.jar and a platform-appropriate app bundle
# Run from the "src/" directory.
#
# macOS  -> produces Claude3270.app  (jpackage --type app-image, no Xcode needed)
# Linux  -> produces claude3270.deb  (jpackage --type deb, requires dpkg-deb)
# Other  -> compiles and builds JAR only; no package step

set -e   # stop on first error

PLATFORM="$(uname -s)"

# --- 1. Compile ----------------------------------------------------------------
# com/tn3270/**/*.java does NOT work on macOS Bash 3.2 (no globstar).
# find is portable across macOS, Linux, and Windows Git Bash.
echo "==> Compiling..."
find com/tn3270 -name '*.java' | xargs javac -d .
echo "    Done."

# --- 2. JAR -------------------------------------------------------------------
echo "==> Building JAR..."
echo "Main-Class: com.tn3270.TN3270Emulator" > manifest.txt
jar cvfm TN3270.jar manifest.txt com
echo "    TN3270.jar created."

# --- 3. Stage jpackage input --------------------------------------------------
# jpackage-input/ holds only the files that belong inside the app bundle.
# Never use "--input ." -- that would embed all source files in the package.
echo "==> Staging jpackage input..."
cp TN3270.jar jpackage-input/
echo "    Done."

# --- 4. Package ---------------------------------------------------------------
case "$PLATFORM" in

  Darwin)
    echo "==> Packaging for macOS (app-image, no Xcode CLT required)..."
    # jpackage refuses to overwrite an existing output directory.
    rm -rf Claude3270.app
    jpackage --name "Claude3270" \
      --input jpackage-input \
      --main-jar TN3270.jar \
      --main-class com.tn3270.TN3270Emulator \
      --type app-image \
      --icon jpackage-input/Claude3270.icns
    echo ""
    echo "Done. Claude3270.app produced in the current directory."
    echo "To install:          mv Claude3270.app /Applications/"
    echo "To clear quarantine: xattr -cr /Applications/Claude3270.app"
    ;;

  Linux)
    echo "==> Packaging for Linux (deb, requires dpkg-deb)..."
    rm -f claude3270*.deb
    jpackage --name "claude3270" \
      --input jpackage-input \
      --main-jar TN3270.jar \
      --main-class com.tn3270.TN3270Emulator \
      --type deb \
      --icon jpackage-input/Claude3270.png
    echo ""
    echo "Done. claude3270_1.0_amd64.deb (or similar) produced in the current directory."
    echo "To install: sudo dpkg -i claude3270*.deb"
    ;;

  *)
    echo ""
    echo "Platform '$PLATFORM' -- JAR built but no package step performed."
    echo "Use compile.bat on Windows, or run jpackage manually. See build.txt."
    ;;

esac

echo ""
echo "To run directly without packaging: java -jar TN3270.jar"
echo ""
