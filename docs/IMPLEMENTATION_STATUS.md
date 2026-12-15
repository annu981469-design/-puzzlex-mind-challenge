# PuzzleX implementation status

Last updated: 2026-12-16

Android version: `0.2.0` (versionCode 2). Five JVM puzzle-logic unit tests are included.

## Implemented in the Android app
- Jetpack Compose dashboard with five illustrated game cards.
- Playable local levels: Rope Escape, Picture Quiz, Number Challenge, Memory Test and Daily Brain Challenge.
- Functional Games / Ranks / Profile navigation.
- Device-local profile display name and local game/win counters persisted with SharedPreferences.
- Anonymous Appwrite session creation/restore.
- Appwrite Functions client integration; startup health check.
- Username registration UI calls the server profile endpoint.
- Registered players start server-side game sessions when opening a game.
- Memory match mismatch reveal delay and one-win-per-game-session protection.

## Appwrite backend deployed
Function: `puzzlex-api` (Node.js 22), active deployment `6b21916c8565def8457d`.

Implemented endpoints:
- `GET /health` — smoke tested, HTTP 200.
- `GET /games` — smoke tested, returns all five enabled seeded games.
- `GET /profile` — smoke tested; returns registered=false for an account with no profile.
- `POST /profile/register` — validates username format and reserves normalized usernames with a unique registry row; creates player, wallet and statistics rows.
- `POST /game/start` — checks registered profile and enabled game, then creates a one-hour game session. Profile provisioning cleans up partial rows if any dependent row fails.

Live smoke tests on the active deployment: `/health` 200, `/games` 200 (five games), `/profile` 200, invalid username 400, and unregistered `/game/start` 403. The function uses Appwrite's per-execution `x-appwrite-key`; no admin API key is embedded in the APK.

## Not yet production-complete
- Game completion verification and trusted score submission are not implemented. Local game wins must not be treated as leaderboard wins.
- Weekly leaderboard ranking, weekly reset, trophies, streaks and cloud history/stat aggregation are not active.
- Rewarded ads and server-side ad network SSV verification are not integrated. Coin balance remains zero; no client-side coin minting is allowed.
- Hints/extra lives/retries are not connected to a verified coin wallet.
- The Android APK has not yet been installed and exercised on a physical phone. GitHub CI compile and unit-test results are not a substitute for device testing.
- Username-only identity cannot recover an anonymous Appwrite session after app data loss or reinstall. Username is a public handle, not proof of account ownership.

## Release validation checklist
1. Wait for the latest GitHub Actions run to pass Build debug APK and Run unit tests.
2. Install the APK on a physical Android device; grant internet access.
3. Confirm Appwrite session and API health status.
4. Register a unique username and verify the player, wallet and statistics rows in Appwrite.
5. Open all five games and verify game sessions are created.
6. Complete the remaining server-authoritative scoring, ads, rewards and leaderboard implementation before any public launch.
