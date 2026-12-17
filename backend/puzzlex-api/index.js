import { Client, ID, Query, TablesDB } from "node-appwrite";

const DATABASE_ID = "puzzlex_main";
const TABLES = {
  players: "players", usernames: "username_registry", games: "game_catalog",
  wallets: "coin_wallets", stats: "player_statistics", sessions: "game_sessions"
};
const json = (res, body, status = 200) => res.json(body, status);
const userIdFrom = (req) => req.headers["x-appwrite-user-id"] || req.headers["X-Appwrite-User-Id"];

export default async ({ req, res, log, error }) => {
  try {
    const userId = userIdFrom(req);
    if (!userId) return json(res, { ok: false, error: "AUTH_REQUIRED" }, 401);
    const key = req.headers["x-appwrite-key"];
    if (!key) return json(res, { ok: false, error: "FUNCTION_KEY_MISSING" }, 500);
    const client = new Client().setEndpoint(process.env.APPWRITE_FUNCTION_API_ENDPOINT).setProject(process.env.APPWRITE_FUNCTION_PROJECT_ID).setKey(key);
    const db = new TablesDB(client);
    const path = (req.path || "/").replace(/\/+$/, "") || "/";
    const body = req.body ? (req.bodyJson || {}) : {};

    if (req.method === "GET" && path === "/health") {
      return json(res, { ok: true, service: "puzzlex-api", version: 1 });
    }

    if (req.method === "GET" && path === "/games") {
      const rows = await db.listRows({ databaseId: DATABASE_ID, tableId: TABLES.games, queries: [Query.equal("enabled", true), Query.orderAsc("sort_order"), Query.limit(20)] });
      return json(res, { ok: true, games: rows.rows });
    }

    if (req.method === "GET" && path === "/profile") {
      const rows = await db.listRows({ databaseId: DATABASE_ID, tableId: TABLES.players, queries: [Query.equal("auth_user_id", userId), Query.limit(1)] });
      if (!rows.rows.length) return json(res, { ok: true, registered: false, player: null });
      const player = rows.rows[0];
      const wallet = await db.getRow({ databaseId: DATABASE_ID, tableId: TABLES.wallets, rowId: player.$id }).catch(() => null);
      const stats = await db.getRow({ databaseId: DATABASE_ID, tableId: TABLES.stats, rowId: player.$id }).catch(() => null);
      return json(res, { ok: true, registered: true, player, wallet, stats });
    }

    if (req.method === "POST" && path === "/profile/register") {
      const username = String(body.username || "").trim();
      if (!/^[A-Za-z0-9_]{3,24}$/.test(username)) return json(res, { ok: false, error: "USERNAME_FORMAT", message: "Use 3-24 letters, numbers or underscore." }, 400);
      const normalized = username.toLowerCase();
      const existing = await db.listRows({ databaseId: DATABASE_ID, tableId: TABLES.players, queries: [Query.equal("auth_user_id", userId), Query.limit(1)] });
      if (existing.rows.length) {
        const current = existing.rows[0];
        const oldNormalized = String(current.username_normalized || "").toLowerCase();
        if (oldNormalized !== normalized) {
          try {
            const reservation = await db.createRow({ databaseId: DATABASE_ID, tableId: TABLES.usernames, rowId: normalized, data: { username_normalized: normalized, player_id: current.$id, created_at: new Date().toISOString() } });
          } catch (reserveError) {
            if (reserveError?.code === 409) {
              const owner = await db.getRow({ databaseId: DATABASE_ID, tableId: TABLES.usernames, rowId: normalized }).catch(() => null);
              if (!owner || owner.player_id !== current.$id) return json(res, { ok: false, error: "USERNAME_TAKEN", message: "That username is already taken." }, 409);
            } else throw reserveError;
          }
        } else {
          await db.getRow({ databaseId: DATABASE_ID, tableId: TABLES.usernames, rowId: normalized }).catch(async () => db.createRow({ databaseId: DATABASE_ID, tableId: TABLES.usernames, rowId: normalized, data: { username_normalized: normalized, player_id: current.$id, created_at: new Date().toISOString() } }));
        }
        const player = await db.updateRow({ databaseId: DATABASE_ID, tableId: TABLES.players, rowId: current.$id, data: { username, username_normalized: normalized, display_name: username } });
        if (oldNormalized && oldNormalized !== normalized) {
          const oldReservation = await db.getRow({ databaseId: DATABASE_ID, tableId: TABLES.usernames, rowId: oldNormalized }).catch(() => null);
          if (oldReservation?.player_id === current.$id) await db.deleteRow({ databaseId: DATABASE_ID, tableId: TABLES.usernames, rowId: oldNormalized }).catch(() => {});
        }
        return json(res, { ok: true, alreadyRegistered: true, player }, 200);
      }
      const playerId = ID.unique();
      const now = new Date().toISOString();
      await db.createRow({ databaseId: DATABASE_ID, tableId: TABLES.usernames, rowId: normalized, data: { username_normalized: normalized, player_id: playerId, created_at: now } });
      try {
        const player = await db.createRow({ databaseId: DATABASE_ID, tableId: TABLES.players, rowId: playerId, data: { auth_user_id: userId, username, username_normalized: normalized, display_name: username, created_at: now, status: "active" } });
        await db.createRow({ databaseId: DATABASE_ID, tableId: TABLES.wallets, rowId: playerId, data: { player_id: playerId, balance: 0, updated_at: now } });
        await db.createRow({ databaseId: DATABASE_ID, tableId: TABLES.stats, rowId: playerId, data: { player_id: playerId, games_played: 0, games_won: 0, total_score: 0, current_streak: 0, best_streak: 0, updated_at: now } });
        return json(res, { ok: true, player, wallet: { balance: 0 } }, 201);
      } catch (e) {
        await Promise.all([
          db.deleteRow({ databaseId: DATABASE_ID, tableId: TABLES.players, rowId: playerId }).catch(() => {}),
          db.deleteRow({ databaseId: DATABASE_ID, tableId: TABLES.wallets, rowId: playerId }).catch(() => {}),
          db.deleteRow({ databaseId: DATABASE_ID, tableId: TABLES.stats, rowId: playerId }).catch(() => {}),
          db.deleteRow({ databaseId: DATABASE_ID, tableId: TABLES.usernames, rowId: normalized }).catch(() => {})
        ]);
        throw e;
      }
    }

    if (req.method === "POST" && path === "/game/start") {
      const profiles = await db.listRows({ databaseId: DATABASE_ID, tableId: TABLES.players, queries: [Query.equal("auth_user_id", userId), Query.limit(1)] });
      if (!profiles.rows.length) return json(res, { ok: false, error: "PROFILE_REQUIRED" }, 403);
      const gameKey = String(body.gameKey || "");
      const game = await db.listRows({ databaseId: DATABASE_ID, tableId: TABLES.games, queries: [Query.equal("game_key", gameKey), Query.equal("enabled", true), Query.limit(1)] });
      if (!game.rows.length) return json(res, { ok: false, error: "GAME_NOT_FOUND" }, 404);
      const now = new Date();
      const session = await db.createRow({ databaseId: DATABASE_ID, tableId: TABLES.sessions, rowId: ID.unique(), data: { player_id: profiles.rows[0].$id, game_key: gameKey, status: "active", started_at: now.toISOString(), expires_at: new Date(now.getTime() + 60 * 60 * 1000).toISOString(), challenge_version: game.rows[0].content_version } });
      return json(res, { ok: true, session });
    }

    return json(res, { ok: false, error: "NOT_FOUND" }, 404);
  } catch (e) {
    error(e?.stack || String(e));
    const code = e?.code === 409 ? "USERNAME_TAKEN" : "SERVER_ERROR";
    return json(res, { ok: false, error: code, message: code === "USERNAME_TAKEN" ? "That username is already taken." : "The service could not complete this request." }, e?.code === 409 ? 409 : 500);
  }
};