# Olym Scanner — Android source
Experimental offline screenshot scanner, not affiliated with Olymp Trade. No live price feed, AI model, broker login, auto-trading or tested trading accuracy. The algorithm compares colored-pixel vertical centroids in the last half of the selected image region; this is not reliable price or indicator analysis. Use for UI/demo only, not trading decisions.
## Build APK
1. Install Android Studio and Android SDK Platform 35, with JDK 17.
2. Extract this ZIP and open the OlymTradeScanner folder in Android Studio.
3. Let Gradle sync and download Android Gradle Plugin 8.7.3.
4. Choose Build > Generate App Bundles or APKs > Generate APKs (menu names vary by Android Studio version).
5. Locate app/build/outputs/apk/debug/app-debug.apk.
6. Transfer to Android and install. Android may ask permission to install unknown apps; only install an APK you built or trust.
The Gradle wrapper and binary APK are not included. Android Studio can use its installed Gradle or generate a wrapper. Build has not been run in the provided environment.
## Use
Choose a screenshot, drag over the candle chart only, press SCAN. No image is sent to a server. Green/red objects and indicators can distort results.

## GitHub Actions (browser/phone)
1. Create a GitHub repository, e.g. OlymScanner.
2. Upload all files and folders from the extracted OlymTradeScanner folder to the repository root. Make sure .github/workflows/android.yml is included (hidden folder).
3. Open the repository Actions tab, select Build Android APK, and click Run workflow. Or push to main.
4. Wait for completion. Open the run and download OlymScanner-debug-apk under Artifacts. Extract the downloaded ZIP to get app-debug.apk.
5. Transfer/install on Android if you trust the build. The APK is a debug build, not a Play Store release.
Build has not been executed or verified here. If it fails, inspect the Actions logs.
