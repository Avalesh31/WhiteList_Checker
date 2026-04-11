# WhiteList Checker

WhiteList Checker is an AI-based, AI-assisted Android project for checking whether mobile internet access behaves like a whitelist-only connection.

The app is aimed at quick field testing on Android devices: it checks a curated whitelist, a blacklist of expected blocked sites, and individual user-provided targets, then shows a simple verdict with details.

Important note: the app itself does not require cloud AI to run. "AI-based" here refers to the project workflow and implementation process.

## Current Status

The repository is currently in `v0.9-beta` preparation.

Implemented in the current local state:

- Express check for a small high-signal set of sites
- Settings-based extended/full checks
- Live progress and verdict disclaimer
- Result grouping by site categories
- Manual check for any site or IP
- Local test history storage
- Bundled site lists with cache and remote refresh support
- Periodic list updates via WorkManager
- Operator detection and Wi-Fi/VPN warning logic

Still in progress:

- final polish for settings persistence and some UX details
- backlog cleanup before public beta

## What The App Does

WhiteList Checker helps answer questions like:

- Is the whitelist currently active on this mobile connection?
- Are expected non-whitelisted sites actually blocked?
- Does behavior differ by operator or network conditions?

The app computes a simple green/yellow/red verdict based on whitelist availability and blacklist blocking ratios.

## Tech Stack

- Kotlin
- Jetpack Compose
- Material 3
- Coroutines
- OkHttp
- WorkManager
- Android min SDK 26

## Project Structure

- `WhiteListChecker/` - Android app and Gradle project
- `lists/site_lists.json` - source lists used during build
- `PLANS.md` / `handoff.md` - local project tracking docs

During build, `lists/site_lists.json` is copied into app assets so the app can work with bundled lists even without a network refresh.

## Local Development

Run commands from:

```powershell
cd WhiteListChecker
```

Recommended checks:

```powershell
./gradlew :app:compileDebugKotlin
./gradlew test
./gradlew lintDebug
```

## Privacy

The app is designed to work locally on-device. It does not depend on a cloud backend for its main functionality.

## Repository Notes

This public repository is intended to contain the Android project and only the files needed to build and understand it.

Local development work folders and internal AI workflow artifacts are kept out of publication.
