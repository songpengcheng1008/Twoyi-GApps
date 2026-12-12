#!/bin/sh
set -eu
cd "$(dirname "$0")"
tmp=$(mktemp -d)
trap 'rm -rf "$tmp"' EXIT
javac --release 17 -d "$tmp" app/src/main/java/com/twoyigapps/probe/Probe.java app/src/main/java/com/twoyigapps/probe/BackendScript.java app/src/main/java/com/twoyigapps/probe/Manager.java app/src/main/java/com/twoyigapps/probe/Journal.java tests/ProbeTest.java tests/ManagerTest.java tests/JournalTest.java app/src/main/java/com/twoyigapps/probe/History.java app/src/main/java/com/twoyigapps/probe/DisplayState.java tests/PresentationTest.java app/src/main/java/com/twoyigapps/probe/ProductInfo.java tests/ProductInfoTest.java app/src/main/java/com/twoyigapps/probe/Capability.java tests/CapabilityTest.java app/src/main/java/com/twoyigapps/probe/MigrationDrill.java tests/MigrationDrillTest.java app/src/main/java/com/twoyigapps/probe/BackendMigration.java tests/BackendMigrationTest.java app/src/main/java/com/twoyigapps/probe/UpgradePackage.java tests/UpgradePackageTest.java app/src/main/java/com/twoyigapps/probe/UpgradePlan.java tests/UpgradePlanTest.java app/src/main/java/com/twoyigapps/probe/VersionGuide.java tests/VersionGuideTest.java app/src/main/java/com/twoyigapps/probe/BackupPins.java app/src/main/java/com/twoyigapps/probe/ScriptBackup.java tests/ScriptBackupTest.java
java -cp "$tmp" com.twoyigapps.probe.ProbeTest

java -cp "$tmp" com.twoyigapps.probe.ManagerTest

java -cp "$tmp" com.twoyigapps.probe.JournalTest

java -cp "$tmp" com.twoyigapps.probe.PresentationTest

java -cp "$tmp" com.twoyigapps.probe.ProductInfoTest

java -cp "$tmp" com.twoyigapps.probe.CapabilityTest

java -cp "$tmp" com.twoyigapps.probe.MigrationDrillTest

java -cp "$tmp" com.twoyigapps.probe.BackendMigrationTest

java -cp "$tmp" com.twoyigapps.probe.UpgradePackageTest

java -cp "$tmp" com.twoyigapps.probe.UpgradePlanTest

java -cp "$tmp" com.twoyigapps.probe.VersionGuideTest

java -cp "$tmp" com.twoyigapps.probe.ScriptBackupTest
