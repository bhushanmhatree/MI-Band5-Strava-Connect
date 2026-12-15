package com.miband5.stravaconnect

import android.content.Context
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.*
import androidx.health.connect.client.records.metadata.Device
import androidx.health.connect.client.records.metadata.Metadata
import java.time.ZoneId

/** Writes to Health Connect (built into Android 14+). Samsung Health imports from it. clientRecordId = idempotent re-sync. */
class HealthConnectWriter(ctx: Context) {
    private val client by lazy { HealthConnectClient.getOrCreate(ctx) }
    private val device = Device(manufacturer = "Xiaomi", model = DEVICE_NAME, type = Device.TYPE_FITNESS_BAND)
    private fun meta(id: String) = Metadata.autoRecorded(device, clientRecordId = id)
    private val zone get() = ZoneId.systemDefault().rules

    companion object {
        val PERMISSIONS = setOf(
            HealthPermission.getWritePermission(SleepSessionRecord::class),
            HealthPermission.getWritePermission(HeartRateRecord::class),
            HealthPermission.getWritePermission(StepsRecord::class),
            HealthPermission.getWritePermission(ExerciseSessionRecord::class),
        )
    }
    suspend fun hasPermissions() = client.permissionController.getGrantedPermissions().containsAll(PERMISSIONS)

    suspend fun write(sleep: List<SleepSession>, hr: List<HrSample>, steps: List<StepsBucket>, workouts: List<Workout>): Int {
        val recs = mutableListOf<Record>()
        sleep.forEach { s ->
            recs += SleepSessionRecord(s.start, zone.getOffset(s.start), s.end, zone.getOffset(s.end), meta(s.id),
                stages = s.stages.map {
                    SleepSessionRecord.Stage(it.start, it.end, when (it.type) {
                        SleepStageType.AWAKE -> SleepSessionRecord.STAGE_TYPE_AWAKE
                        SleepStageType.LIGHT -> SleepSessionRecord.STAGE_TYPE_LIGHT
                        SleepStageType.DEEP -> SleepSessionRecord.STAGE_TYPE_DEEP
                        SleepStageType.REM -> SleepSessionRecord.STAGE_TYPE_REM })
                })
        }
        if (hr.isNotEmpty()) {
            val st = hr.minOf { it.time }; val en = hr.maxOf { it.time }.plusSeconds(1)
            recs += HeartRateRecord(st, zone.getOffset(st), en, zone.getOffset(en), meta("miband5-hr-${st.epochSecond}"),
                hr.map { HeartRateRecord.Sample(it.time, it.bpm.toLong()) })
        }
        steps.forEach { recs += StepsRecord(it.start, zone.getOffset(it.start), it.end, zone.getOffset(it.end), it.count, meta("miband5-steps-${it.start.epochSecond}")) }
        workouts.forEach {
            recs += ExerciseSessionRecord(it.start, zone.getOffset(it.start), it.end, zone.getOffset(it.end), meta(it.id),
                exerciseType = when (it.sport) {
                    SportType.RUN -> ExerciseSessionRecord.EXERCISE_TYPE_RUNNING
                    SportType.WALK -> ExerciseSessionRecord.EXERCISE_TYPE_WALKING
                    SportType.RIDE -> ExerciseSessionRecord.EXERCISE_TYPE_BIKING
                    SportType.OTHER -> ExerciseSessionRecord.EXERCISE_TYPE_OTHER_WORKOUT }, title = "Mi Band 5 workout")
        }
        client.insertRecords(recs)
        return recs.size
    }
}
