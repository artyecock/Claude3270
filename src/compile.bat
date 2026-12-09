@echo off
REM compile.bat -- build TN3270.jar and a Windows app-image folder
REM Run from the "src\" directory (cd /d path\to\Claude3270\src).
REM
REM Requires: Java JDK 11+ on the PATH
REM Produces: Claude3270\ app-image folder in the current directory
REM           Run Claude3270\Claude3270.exe to launch.
REM
REM For an MSI installer instead, see build.txt (requires WiX 3.x on PATH).

setlocal enabledelayedexpansion

echo =^> Compiling...

REM Collect all .java files from com\tn3270 and subdirectories into a temp file list.
REM "dir /s /b" is the Windows equivalent of "find -name".
dir /s /b com\tn3270\*.java > .java_sources.txt 2>nul
if %errorlevel% neq 0 (
    echo ERROR: No .java files found under com\tn3270\
    del /q .java_sources.txt 2>nul
    exit /b 1
)

REM javac accepts an @-prefixed file containing one source path per line.
javac -d . @.java_sources.txt
if %errorlevel% neq 0 (
    echo ERROR: Compilation failed.
    del /q .java_sources.txt 2>nul
    exit /b 1
)
del /q .java_sources.txt
echo     Done.

REM --- JAR ------------------------------------------------------------------
echo =^> Building JAR...
echo Main-Class: com.tn3270.TN3270Emulator> manifest.txt
jar cvfm TN3270.jar manifest.txt com
if %errorlevel% neq 0 (
    echo ERROR: JAR creation failed.
    exit /b 1
)
echo     TN3270.jar created.

REM --- Stage jpackage input -------------------------------------------------
REM jpackage-input\ holds only the files that belong inside the app bundle.
REM Never use "--input ." -- that would embed all source files in the package.
echo =^> Staging jpackage input...
copy /y TN3270.jar jpackage-input\ >nul
echo     Done.

REM --- Package (Windows app-image, no installer tools required) -------------
echo =^> Packaging for Windows (app-image)...
REM jpackage refuses to overwrite an existing output directory.
if exist Claude3270 ( rmdir /s /q Claude3270 )
jpackage --name "Claude3270" ^
  --input jpackage-input ^
  --main-jar TN3270.jar ^
  --main-class com.tn3270.TN3270Emulator ^
  --type app-image ^
  --icon jpackage-input\Claude3270.ico
if %errorlevel% neq 0 (
    echo ERROR: jpackage failed. Ensure JDK 11+ is installed ^(not just JRE^).
    exit /b 1
)

echo.
echo Done. Claude3270\ folder produced in the current directory.
echo To run: Claude3270\Claude3270.exe
echo To distribute: zip the Claude3270\ folder and share it.
echo.
echo To run directly without packaging: java -jar TN3270.jar
echo.

endlocal
