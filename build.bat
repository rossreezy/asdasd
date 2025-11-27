@echo off
setlocal

echo Il2Cpp Metadata Dumper - Build Script
echo ======================================
echo.

if not exist gradle\wrapper\gradle-wrapper.jar (
    echo ERROR: gradle-wrapper.jar not found.
    echo Please download from: https://github.com/gradle/gradle/tree/master/gradle/wrapper
    echo Or run: gradle wrapper --gradle-version 8.0
    echo.
    pause
    exit /b 1
)

echo Building APK...
echo.

call gradlew.bat clean assembleRelease

if %ERRORLEVEL% neq 0 (
    echo.
    echo BUILD FAILED
    echo.
    pause
    exit /b 1
)

echo.
echo ======================================
echo BUILD SUCCESSFUL
echo ======================================
echo.
echo APK location: app\build\outputs\apk\release\app-release.apk
echo.
echo Next steps:
echo 1. Install LSPosed on your device
echo 2. Install app-release.apk
echo 3. Activate module in LSPosed manager
echo 4. Set scope to com.scopely.monopolygo
echo 5. Restart Monopoly GO
echo 6. Check /sdcard/global-metadata.dat
echo.
pause
