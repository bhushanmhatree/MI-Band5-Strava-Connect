package com.miband5.stravaconnect
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant

class TcxBuilderTest {
    @Test fun mentionsMiBand5() {
        val s = Instant.parse("2026-01-01T10:00:00Z")
        val w = Workout(s, s.plusSeconds(600), SportType.RUN, 90, 1500.0, listOf(HrSample(s, 130)))
        assertTrue(TcxBuilder.build(w).contains("Mi Smart Band 5"))
    }
}
