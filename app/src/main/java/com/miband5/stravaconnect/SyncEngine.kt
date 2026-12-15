package com.miband5.stravaconnect

import android.content.Context
import java.time.Instant
import java.time.temporal.ChronoUnit

/** One sync pass: band -> Health Connect (-> Samsung Health) and band workouts -> Strava. */
class SyncEngine(private val ctx: Context, private val band: BandSource = FakeBandSource()) {
    suspend fun run(log: (String) -> Unit) {
        val since = Instant.now().minus(1, ChronoUnit.DAYS)
        val workouts = band.workoutsSince(since)
        val hc = HealthConnectWriter(ctx)
        if (hc.hasPermissions()) {
            val n = hc.write(band.sleepSince(since), band.heartRateSince(since), band.stepsSince(since), workouts)
            log("Health Connect: wrote $n records (Samsung Health will import them)")
        } else log("Health Connect: permission not granted")
        val strava = StravaClient(ctx)
        if (strava.isConnected) workouts.forEach { log(strava.upload(it)) } else log("Strava: not connected")
    }
}
