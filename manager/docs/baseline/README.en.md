# Twoyi GApps v1.1.0 — Native Manager (unofficial)

Feature-frozen from RC1, whose main workflows were tested on Twoyi Android 13 ARM64 on 2026-12-11. Source prepared for signing and final verification, not a published or signed APK. Not affiliated with Twoyi or Google.

## Features and scope
- Native Android UI; no WebView or network permission. Manual root, Google component, Core integrity and GSF ID consistency checks.
- Script-only backup, export and isolated import validation; existing archives retained. No Google account data, database or device identifier backups.
- Explicit transactional upgrade and rollback for three differing files between Core v1.0.1-RC1 and v1.0.1 only.
- Up to 20 local redacted diagnostic records, copy/export and an official Google registration link. No ID rewriting or automatic registration.

## Build and deployment
Keep the original Core v1.0.1-RC1 or v1.0.1 and unchanged Beta2 Manager backend (35 pinned files). Use the same signing certificate as the installed APK. Do not uninstall the previous APK or reinstall working modules. Keep legacy experimental modules disabled and preserve backups. Do not run other transaction tools concurrently. See DEPLOYMENT.md for the independently unverified clean-install procedure.

Application ID: `com.twoyigapps.probe`; versionCode 7; versionName `1.1.0`. Build with AGP 8.7.3, Gradle 8.9, JDK 17 and Android SDK Platform 35. No wrapper included. Use the original build/signing workflow; if it used debug builds, `gradle :app:assembleDebug` requires the original debug keystore. Never publish signing keys. Stop if signing certificates do not match.

## Verification limits
RC1 evidence covers Core checks, backup diagnostics, cross-version log retention, Play Store and Gemini home screen launch. Final v1.1.0 APK is not yet built or tested. Clipboard content, TXT read-back, current Beta2 iOS archive round-trip, clean deployment and real interruption recovery remain unverified. Isolated drills are not power-loss tests. No registration-state migration after reinstall, no guarantee of Play Protect certification, Play Integrity or app compatibility.

Upstream: LiteGapps (wahyu6070); retain LICENSE-LiteGapps and upstream notices. Google APKs are excluded; obtain payloads lawfully and comply with applicable licenses.
