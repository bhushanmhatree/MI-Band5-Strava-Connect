package com.miband5.stravaconnect

import java.time.Duration

/** Builds a TCX file. The <Creator> block makes Strava show the device as "Mi Smart Band 5". */
object TcxBuilder {
    fun build(w: Workout): String {
        val secs = Duration.between(w.start, w.end).seconds
        val hrBy = w.hr.associateBy { it.time.epochSecond }
        val points = if (w.track.isNotEmpty()) w.track.joinToString("") { p ->
            val bpm = w.hr.minByOrNull { kotlin.math.abs(it.time.epochSecond - p.time.epochSecond) }?.bpm
            tp(p.time.toString(), p.lat, p.lon, p.altitude, bpm)
        } else w.hr.joinToString("") { tp(it.time.toString(), null, null, null, it.bpm) }
        val avg = w.hr.takeIf { it.isNotEmpty() }?.map { it.bpm }?.average()?.toInt()
        val max = w.hr.maxOfOrNull { it.bpm }
        return """<?xml version="1.0" encoding="UTF-8"?>
<TrainingCenterDatabase xmlns="http://www.garmin.com/xmlschemas/TrainingCenterDatabase/v2">
 <Activities><Activity Sport="${w.sport.tcx}"><Id>${w.start}</Id>
  <Lap StartTime="${w.start}"><TotalTimeSeconds>$secs</TotalTimeSeconds>
   <DistanceMeters>${w.distanceMeters ?: 0.0}</DistanceMeters>
   <Calories>${w.calories ?: 0}</Calories>
   ${avg?.let { "<AverageHeartRateBpm><Value>$it</Value></AverageHeartRateBpm>" } ?: ""}
   ${max?.let { "<MaximumHeartRateBpm><Value>$it</Value></MaximumHeartRateBpm>" } ?: ""}
   <Intensity>Active</Intensity><TriggerMethod>Manual</TriggerMethod>
   <Track>$points</Track></Lap>
  <Creator xsi:type="Device_t" xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance">
   <Name>$DEVICE_NAME</Name><UnitId>0</UnitId><ProductID>0</ProductID></Creator>
 </Activity></Activities>
</TrainingCenterDatabase>"""
    }
    private fun tp(t: String, lat: Double?, lon: Double?, alt: Double?, bpm: Int?) = buildString {
        append("<Trackpoint><Time>$t</Time>")
        if (lat != null && lon != null) append("<Position><LatitudeDegrees>$lat</LatitudeDegrees><LongitudeDegrees>$lon</LongitudeDegrees></Position>")
        if (alt != null) append("<AltitudeMeters>$alt</AltitudeMeters>")
        if (bpm != null) append("<HeartRateBpm><Value>$bpm</Value></HeartRateBpm>")
        append("</Trackpoint>")
    }
}
