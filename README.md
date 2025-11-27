# Il2Cpp Metadata Dumper (Xposed Module)

LSPosed/Xposed module to dump decrypted Il2Cpp global-metadata.dat from **Monopoly GO** (com.scopely.monopolygo).

## Features

- Hooks into libil2cpp.so loading
- Locates s_GlobalMetadata symbol in memory
- Dumps decrypted metadata to `/sdcard/global-metadata.dat`
- Verifies magic signature (0xFAB11BAF)
- Reads metadata size from header

## Requirements

- Android device with root access
- LSPosed or Xposed framework installed
- Monopoly GO installed

## Installation

1. Install LSPosed from https://github.com/LSPosed/LSPosed
2. Install this module APK
3. Activate module in LSPosed manager
4. Enable module scope for `com.scopely.monopolygo` only
5. Restart Monopoly GO

## Usage

1. Open Monopoly GO
2. Wait ~5 seconds for the game to load
3. Check `/sdcard/global-metadata.dat` for output
4. Check LSPosed/Xposed logs for status messages

## Output

Metadata file will be saved to `/sdcard/global-metadata.dat`

## Next Steps

After obtaining `global-metadata.dat`:

1. Extract `libil2cpp.so` from the APK:
   ```
   apktool d MonopolyGO.apk
   copy lib\arm64-v8a\libil2cpp.so .
   ```

2. Run Il2CppDumper:
   ```
   Il2CppDumper.exe libil2cpp.so global-metadata.dat output_folder
   ```

3. This generates:
   - `dump.cs` - C# class definitions
   - `stringliteral.json` - All string literals including Adjust event tokens

## Troubleshooting

### Module not working
- Ensure LSPosed is properly installed
- Check module is activated in LSPosed manager
- Verify scope is set to `com.scopely.monopolygo`
- Check Xposed logs for errors

### No metadata file created
- Check logcat: `adb logcat -s Il2CppMetadataDumper:V`
- Ensure `/sdcard/` is writable
- Wait longer after game starts (metadata loads after libil2cpp.so)

### Invalid metadata
- Check log for signature mismatch
- Il2Cpp version may be incompatible
- Try dumping with GameGuardian as fallback

## Building

```bash
gradlew assembleRelease
```

Output: `app/build/outputs/apk/release/app-release.apk`

## License

This project is for educational purposes only.
