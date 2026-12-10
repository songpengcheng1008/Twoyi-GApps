# Twoyi GApps

[简体中文](README.md) · [Release and maintenance guide (Chinese)](发布与维护指南.md) · [Changelog](CHANGELOG.md)

Twoyi GApps is an unofficial Google Play compatibility module for Twoyi on iOS. It copies and merges selected Android system directories and uses KernelSU boot scripts to bind-mount them. The original system partition stays intact and SELinux remains enforcing.

## Compatibility and verification

| Item | Environment or result |
| --- | --- |
| Twoyi Android environment | `twoyi_arm64`, Android 13 / SDK 33, `arm64-v8a` |
| Device-tested RC1 baseline | Custom KernelSU 3.3.1 (32680-5), kernel 5.10.0-neo |
| Verified on RC1 | Google Play sign-in, network access, app download, installation and launch, and one persistent boot |
| Pending device verification | Fresh v1.0 installs, the legacy cleanup tool, repeated cold starts, long-term stability, Play Integrity and certification status |

## Build the installer locally

Use Python 3.11 or later and obtain your own authorized copy of the original `LiteGapps-core-arm64-13.0-20261204-official.zip` archive. Run this command from the repository root:

```sh
python3 core/build.py /path/to/LiteGapps-core-arm64-13.0-20261204-official.zip -o Twoyi-GApps-Android13-arm64-v1.0.zip
```

The builder verifies the SHA-256 hash and size of three APKs and three permission XML files. The GitHub Release provides the source. Build the installation ZIP locally.

## Install and verify

1. Back up your Twoyi data. Install the locally built ZIP through KernelSU on a matching environment.
2. Check for `PREPARE PASS: guarded automatic mount enabled for next boot.`, then fully exit and reopen Twoyi.
3. Run the module's **Action** in KernelSU. Check for `PERSISTENT BOOT PASS; next boot enabled.`, then test Google Play sign-in, downloads and app launch.

Existing RC1 users can stay on RC1. The installer rejects an existing module with the same ID, `twoyi_gapps_core`. See the [maintenance guide](发布与维护指南.md) for pre-installation checks, legacy cleanup and recovery.

## Repository layout and notices

- [core/](core/) contains the KernelSU mount module and Python builder.
- [cleanup/](cleanup/) contains a manual cleanup guard for a specific legacy LiteGapps installer.
- The [upstream LiteGapps license notice](core/LICENSE-LiteGapps) is preserved verbatim. Google APKs belong to their respective rights holders. The repository and release source archives contain neither Google APKs nor permission XML files. This community adaptation has no affiliation with Twoyi, Google or LiteGapps.

Before opening an issue, redact accounts, unique device identifiers and other sensitive information from any logs you share.
