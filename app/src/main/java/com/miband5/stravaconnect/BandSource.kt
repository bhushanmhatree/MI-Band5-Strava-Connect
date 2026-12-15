package com.miband5.stravaconnect

import java.time.Instant
import java.time.temporal.ChronoUnit

/**
 * The ONLY thing the rest of the app knows about the band.
 * TODO(phase 1): implement GadgetbridgeBandSource (Huami BLE protocol, auth key) in :band module.
 */
interface BandSource {
    suspend fun workoutsSince(t: Instant): List<Workout>
    suspend fun sleepSince(t: Instant): List<SleepSession>
    suspend fun heartRateSince(t: Instant): List<HrSample>
    suspend fun stepsSince(t: Instant): List<StepsBucket>
}

/** Demo data so Strava + Health Connect can be verified before the BLE layer exists. */
class FakeBandSource : BandSource {
    override suspend fun workoutsSince(t: Instant): List<Workout> {
        val end = Instant.now().minus(5, ChronoUnit.MINUTES).truncatedTo(ChronoUnit.SECONDS)
        val start = end.minus(20, ChronoUnit.MINUTES)
        val hr = (0 until 20).map { HrSample(start.plus(it.toLong(), ChronoUnit.MINUTES), 120 + it % 30) }
        return listOf(Workout(start, end, SportType.WALK, 110, 1800.0, hr))
    }
    override suspend fun sleepSince(t: Instant): List<SleepSession> {
        val end = Instant.now().minus(6, ChronoUnit.HOURS).truncatedTo(ChronoUnit.SECONDS)
        val s = end.minus(7, ChronoUnit.HOURS)
        return listOf(SleepSession(s, end, listOf(
            SleepStage(s, s.plus(3, ChronoUnit.HOURS), SleepStageType.LIGHT),
            SleepStage(s.plus(3, ChronoUnit.HOURS), s.plus(5, ChronoUnit.HOURS), SleepStageType.DEEP),
            SleepStage(s.plus(5, ChronoUnit.HOURS), end, SleepStageType.REM))))
    }
    override suspend fun heartRateSince(t: Instant): List<HrSample> {
        val now = Instant.now().truncatedTo(ChronoUnit.MINUTES)
        return (1..30).map { HrSample(now.minus(it.toLong() * 10, ChronoUnit.MINUTES), 60 + it % 15) }
    }
    override suspend fun stepsSince(t: Instant): List<StepsBucket> {
        val now = Instant.now().truncatedTo(ChronoUnit.HOURS)
        return listOf(StepsBucket(now.minus(1, ChronoUnit.HOURS), now, 640))
    }
}
