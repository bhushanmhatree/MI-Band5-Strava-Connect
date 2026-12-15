# MI Band 5 Strava Connect
One Android app (14+) that reads a Xiaomi Mi Smart Band 5 over Bluetooth and syncs:
- **Workouts -> Strava** (activities are labelled "Mi Band 5")
- **Sleep, heart rate, steps, workouts -> Health Connect -> Samsung Health**

No Zepp Life, no Strava-side juggling, no extra Health Connect app (built into Android 14+).
*Unofficial. Not affiliated with Xiaomi, Strava or Samsung.*

## Setup
1. Create a Strava API app (strava.com/settings/api), callback domain `callback`.
2. Add to `local.properties`: `strava.clientId=...` and `strava.clientSecret=...`
3. Open in Android Studio / Cursor terminal: `gradle wrapper` (once), then `./gradlew installDebug`.
4. In the app: Connect Strava -> Allow Health Connect -> Sync now (demo data).
5. In Samsung Health: Settings -> Health Connect -> allow it to read from this app.

Status and roadmap: [docs/PLAN.md](docs/PLAN.md). License: AGPL-3.0.
