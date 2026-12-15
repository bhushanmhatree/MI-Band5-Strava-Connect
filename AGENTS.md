# MI Band 5 Strava Connect

## Goal

Build one Android 14+ app that reads a Xiaomi Mi Smart Band 5 over Bluetooth and syncs workouts to Strava plus sleep, heart rate, steps, and workouts to Health Connect.

## Project rules

- Android 14+ only; keep `minSdk` at 34.
- The project is AGPL-3.0.
- No local builds. CI is the source of truth.
- All band access goes through `BandSource`; never call BLE from UI or sync code.
- Give every written record a stable ID (`clientRecordId` / Strava `external_id`) so syncs are idempotent.
- Never log health data, tokens, or Strava secrets. Keep secrets in `local.properties` only.
- Every Strava activity must mention "Mi Band 5" in its name, description, and TCX creator.
- Keep changes small and add a unit test for pure logic such as TCX builders and mappers.
- PR descriptions must include what the user should test.
