# v1.1.1 frozen distribution files

This directory contains the original verified source and backend ZIPs, trusted upgrade fixture, unified source bundle, and [Native Manager v1.1.1 APK](Twoyi-GApps-v1.1.1-Native-Manager.apk). Verify downloads against [SHA256SUMS.txt](SHA256SUMS.txt).

The supplied APK has applicationId `com.twoyigapps.probe`, versionName `1.1.1`, versionCode 17, compileSdk 35, minSdk 26, targetSdk 33, and no enabled debuggable manifest attribute. JAR v1 verification and independent APK v2 signature and content digest verification passed. Its certificate (CN=Android Debug) matches the available v1.1.0 APK certificate. This preserves signing compatibility with that APK; it is not a dedicated production signing identity. No private signing key is distributed. See [verification record](../../docs/releases/v1.1.1.md).

The full local Core installer with Google APKs is deliberately excluded. This directory is not a GitHub Release; see the Releases page for publication status.
