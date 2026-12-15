package com.miband5.stravaconnect

import java.time.Instant

const val DEVICE_NAME = "Mi Smart Band 5"

enum class SportType(val tcx: String, val strava: String) {
    RUN("Running", "Run"), WALK("Other", "Walk"), RIDE("Biking", "Ride"), OTHER("Other", "Workout")
}
data class HrSample(val time: Instant, val bpm: Int)
data class Workout(
    val start: Instant, val end: Instant, val sport: SportType,
    val calories: Int?, val distanceMeters: Double?, val hr: List<HrSample>,
    val track: List<GpsPoint> = emptyList(),
) { val id get() = "miband5-${start.epochSecond}" }
data class GpsPoint(val time: Instant, val lat: Double, val lon: Double, val altitude: Double?)
enum class SleepStageType { AWAKE, LIGHT, DEEP, REM }
data class SleepStage(val start: Instant, val end: Instant, val type: SleepStageType)
data class SleepSession(val start: Instant, val end: Instant, val stages: List<SleepStage>) {
    val id get() = "miband5-sleep-${start.epochSecond}"
}
data class StepsBucket(val start: Instant, val end: Instant, val count: Long)
