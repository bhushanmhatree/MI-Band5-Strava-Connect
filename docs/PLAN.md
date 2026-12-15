# MI Band 5 Strava Connect: plan

Android 14+ only. Public release. Band -> Room (later) -> Health Connect (-> Samsung Health) and Strava.

## Phases

1. [x] Scaffold + demo sync: Strava OAuth and TCX upload, Health Connect writer, and demo data.
2. [ ] CI green + device validation: verify the GitHub Actions build, then run **Sync now** on a real phone and confirm Samsung Health receives data and Strava shows an activity.
3. [ ] BLE `:band` module: Gadgetbridge-derived Huami BLE, auth-key onboarding, and a foreground connection service.
4. [ ] Room + incremental sync: persist data and add a sync cursor.
5. [ ] Phone GPS: record routes because Mi Band 5 has no GPS.

## Public-release checklist
- Strava: submit app for review to lift the single-athlete limit; follow Strava brand guidelines
  ("Compatible with Strava", orange/white logo rules). CHECK whether "Strava" may appear in the app name;
  fallback name: "Band Connect for Strava".
- Strava client secret: move token exchange/refresh to a tiny serverless proxy (a secret in an APK is extractable).
- Google Play: Health Connect permissions declaration, privacy policy URL, data-safety form, foreground service declaration.
- Trademarks: "Mi"/"Xiaomi"/"Samsung Health"/"Strava" used only descriptively; keep the non-affiliation notice.
- Samsung Health Data SDK direct write needs Samsung partner approval; Health Connect path does not.
