# MI Band 5 Strava Connect: plan
Android 14+ only. Public release. Band -> Room (later) -> Health Connect (-> Samsung Health) and Strava.

## Status
- [x] Scaffold, Strava OAuth + TCX upload, Health Connect writer, demo sync
- [ ] Phase 0 spikes: run "Sync now" on a real phone; confirm Samsung Health shows data, Strava shows activity
- [ ] :band module: Gadgetbridge-derived Huami BLE (auth key onboarding, foreground service)
- [ ] Room DB + incremental sync cursor
- [ ] Phone GPS recording for routes (Mi Band 5 has no GPS)
- [ ] Settings, per-destination toggles, error surface

## Public-release checklist
- Strava: submit app for review to lift the single-athlete limit; follow Strava brand guidelines
  ("Compatible with Strava", orange/white logo rules). CHECK whether "Strava" may appear in the app name;
  fallback name: "Band Connect for Strava".
- Strava client secret: move token exchange/refresh to a tiny serverless proxy (a secret in an APK is extractable).
- Google Play: Health Connect permissions declaration, privacy policy URL, data-safety form, foreground service declaration.
- Trademarks: "Mi"/"Xiaomi"/"Samsung Health"/"Strava" used only descriptively; keep the non-affiliation notice.
- Samsung Health Data SDK direct write needs Samsung partner approval; Health Connect path does not.
