# Twoyi GApps v1.1.1 (unofficial)

An unofficial adaptation for Twoyi Android 13 ARM64. Upstream LiteGapps: wahyu6070; upstream notices and licenses are retained.

- [Core v1.0.1](core/): source and local build tools; no Google APK redistribution.
- [Manager Backend v1.1.0](backend/): KernelSU management backend.
- [Native Manager v1.1.1](manager/): Android source, applicationId `com.twoyigapps.probe`, versionCode 17.
- [Deployment](docs/release-v1.1.1/DEPLOYMENT.md), [build](docs/release-v1.1.1/BUILD-AND-PUBLISH.md), [test results](docs/release-v1.1.1/TEST-RESULTS.md).
- [Distribution files including Manager APK](dist/v1.1.1/)
- [APK verification and publication status](docs/releases/v1.1.1.md)
- [Releases](https://github.com/songpengcheng1008/Twoyi-GApps/releases).

For healthy existing installations, update only the compatible-signed Manager APK. The owner confirmed all 15 RC1 existing-environment regression scenarios. The host baseline is 1004/1004; Final Java rerun is 671/671. Fresh deployment and actual Android interruption recovery are deferred. Full-instance restoration and cross-reinstallation Google registration recovery are not implemented. Upgrades are restricted to trusted built-in routes.
