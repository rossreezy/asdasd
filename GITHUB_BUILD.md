# Il2Cpp Metadata Dumper - Xposed Module

## Build on GitHub

1. Create a new repository on GitHub
2. Upload all files from this folder
3. GitHub Actions will automatically build the APK
4. Download from Actions tab → Build Xposed Module → Artifacts

## Files to Upload

Upload the entire `Il2CppMetadataDumper` folder contents:
- `.github/workflows/build.yml`
- `app/` folder
- `gradle/` folder
- `build.gradle`
- `settings.gradle`
- `gradle.properties`
- `gradlew`
- `gradlew.bat`
- `README.md`

## After Building

1. Download the APK from GitHub Actions artifacts
2. Install on your device
3. Install LSPosed from https://github.com/LSPosed/LSPosed
4. Activate the module in LSPosed
5. Set scope to `com.scopely.monopolygo`
6. Restart Monopoly GO
7. Check `/sdcard/global-metadata.dat`

## How it Works

The module hooks:
- `System.loadLibrary0()` to detect when libil2cpp.so loads
- Searches memory for s_GlobalMetadata pointer
- Verifies 0xFAB11BAF magic signature
- Dumps decrypted metadata to /sdcard/

## Troubleshooting Zygisk Module

If the Zygisk module didn't work:
- Check Magisk/KernelSU logs for injection errors
- Verify Zygisk is enabled in Magisk settings
- Ensure module scope is set correctly
- Check `/data/local/tmp/` for dump files

This Xposed approach uses Java hooks instead of native code injection, which may work better on some devices.
