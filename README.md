# PuzzleX – Mind Challenge

**Play. Think. Conquer.**

PuzzleX is an Android brain-game app built with Kotlin, Jetpack Compose and Appwrite.

## Game modes
- Arrow Puzzle
- Picture Quiz
- Number Challenge
- Memory Test
- Daily Brain Challenge

## Android setup
1. Open this repository in Android Studio.
2. Use JDK 17 and Android SDK 35.
3. In Appwrite Console, add an Android platform to project `puzzlex-mind-challenge` with package name `com.puzzlex.mindchallenge`.
4. Sync Gradle and run the `app` configuration.

Appwrite endpoint: `https://sgp.cloud.appwrite.io/v1`  
Appwrite project ID: `6b1eebbb00347652cd36`

## Security model
- The app uses Appwrite Anonymous Sessions for device-bound identity.
- A username is a public handle, not an authentication secret.
- Clearing app data, uninstalling, or changing devices can permanently lose access to an anonymous account.
- No Appwrite API key belongs in the Android app.
- Wallet, rewards, scores, game outcomes and leaderboards must be written only by trusted server functions.

## Current status
The repository currently contains the initial Compose dashboard and Appwrite client configuration. Authentication UI, the five playable games, server functions, reward verification, leaderboard processing and production permissions are still in progress. See [implementation status](docs/IMPLEMENTATION_STATUS.md).
