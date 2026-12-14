# PuzzleX implementation status

## Product decisions
- Android app built with Kotlin and Jetpack Compose.
- Appwrite is the only backend.
- Username-only onboarding uses an Appwrite Anonymous Session as the device identity.
- A username is a public handle, not proof of account ownership.
- Reinstalling the app, clearing app data, or changing devices loses the anonymous session; username-only recovery is not supported.
- Coins, ad rewards, game outcomes, wins, and leaderboard scores must be validated server-side.
- Never ship an Appwrite API key in the APK.

## Existing Appwrite resources
- Project: `puzzlex-mind-challenge` (region `sgp`)
- TablesDB database: `puzzlex_main`
- 13 initial tables exist: players, username_registry, game_catalog, coin_wallets, game_history, game_sessions, coin_transactions, player_statistics, leaderboard_weekly, reward_claims, player_trophies, daily_challenges, player_streaks.
- Storage bucket: `game_assets` was provisioned earlier.
- No Appwrite Functions were present at the start of this implementation.

## Repository milestone
This commit adds the initial Android/Compose project shell and a dark dashboard showing the five planned game modes. It is a UI scaffold only: game logic, account onboarding, Appwrite calls, ad verification, secure scoring, leaderboards, and trophies are not yet implemented.

## Next milestones
1. Add and test Appwrite anonymous-session onboarding and persistent session restore.
2. Implement server-side username reservation and player initialization.
3. Implement server-issued game sessions and validated result submission.
4. Implement reward claim verification and coin ledger.
5. Implement weekly leaderboard aggregation, statistics, streaks, and trophies.
6. Build and test all five games and accessibility/responsive states.
7. Configure least-privilege table permissions and deploy functions.
8. Run Android build, unit tests, integration tests, and security review before release.
