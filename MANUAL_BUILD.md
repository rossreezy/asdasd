# Manual Build Instructions

Your network is blocking Maven repository access. Here are alternative build methods:

## Option 1: Use GitHub Actions (Recommended)

1. Create a GitHub repository
2. Upload this project to GitHub
3. Push to trigger the workflow in `.github/workflows/build.yml`
4. Download the built APK from Actions artifacts

## Option 2: Build on Android Device (Termux)

```bash
# Install Termux from F-Droid
pkg install wget
wget https://github.com/LSPosed/LSPosed/releases/download/v1.9.2/LSPosed-v1.9.2-7024-zygisk-release.zip

# Or use the pre-made module approach
```

## Option 3: Build with Android Studio

1. Install Android Studio
2. Open this project
3. Sync Gradle (it will download offline if needed)
4. Build > Build Bundle(s) / APK(s) > Build APK(s)

## Option 4: Use Pre-Built Xposed Template

Since AGP is not accessible, I'll create a simpler approach using the Zygisk module you already have.

The Zygisk module you modified earlier (`Zygisk-Il2CppDumper-MODIFIED.zip`) can be built via GitHub Actions:

1. Go to https://github.com and create new repository
2. Upload Zygisk-Il2CppDumper-MODIFIED.zip contents
3. GitHub Actions will automatically build the module
4. Download from Actions tab

This will give you a working module that dumps metadata directly.
