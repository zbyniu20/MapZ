package com.MapZ.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.net.SocketTimeoutException
import java.net.UnknownHostException

/** Testy czystej logiki wokół serwera tras: zapis trasy, klasyfikacja błędów, czas dojazdu w State. */
class RouteApiLogicTest {

    private val route = RouteResult(
        points = listOf(GeoPoint(52.0, 5.0), GeoPoint(52.001, 5.001), GeoPoint(52.002, 5.002)),
        distanceM = 250.0, timeMs = 30_000,
        instructions = listOf(
            Instruction("Jedź prosto", Sign.CONTINUE, 120.0, 0, 15_000),
            Instruction("Zjedź zjazdem w prawo na A2", Sign.KEEP_RIGHT, 130.0, 1, 15_000).also { it.exitNo = "12" },
            Instruction("Cel", Sign.FINISH, 0.0, 2, 0)
        ),
        speedLimits = listOf(SpeedInterval(0, 2, 50))
    )

    @Test fun deserialize_garbage_isNull() {
        assertNull(RouteApi.deserialize("to nie jest json"))
        assertNull(RouteApi.deserialize("{\"v\":2}"))
    }

    @Test fun failureKind_separatesNetworkRateLimitAndMonthlyCap() {
        assertEquals(RouteApi.FailureKind.NO_NETWORK, RouteApi.failureKind(UnknownHostException("x")))
        assertEquals(RouteApi.FailureKind.SERVER_BUSY, RouteApi.failureKind(SocketTimeoutException("t")))
        val rate = RouteApi.RouteServerException("limit", RouteApi.ServerErrorKind.RATE_LIMIT)
        val cap = RouteApi.RouteServerException("cap", RouteApi.ServerErrorKind.MONTHLY_CAP)
        assertEquals(RouteApi.FailureKind.SERVER_BUSY, RouteApi.failureKind(rate))
        assertEquals(RouteApi.FailureKind.MONTHLY_CAP, RouteApi.failureKind(cap))
        assertEquals(RouteApi.FailureKind.OTHER, RouteApi.failureKind(IllegalStateException("brak trasy")))
    }

    @Test fun rerouteFailureText_hasDistinctMessages() {
        val offline = RouteApi.rerouteFailureText(UnknownHostException("x"))
        val rate = RouteApi.rerouteFailureText(RouteApi.RouteServerException("l", RouteApi.ServerErrorKind.RATE_LIMIT))
        val cap = RouteApi.rerouteFailureText(RouteApi.RouteServerException("c", RouteApi.ServerErrorKind.MONTHLY_CAP))
        assertTrue(offline.startsWith("Brak sieci"))
        assertTrue(rate.contains("Zbyt wiele"))
        assertTrue(cap.contains("miesięczny limit"))
    }

    @Test fun etaMs_doesNotCountTrafficDelayAlreadyInPace() {
        val pr = NavProgress(0.0, 5000.0, 600_000, null, 0.0, false, alongM = 100.0)
        val jam = TrafficIncident(GeoPoint(52.0, 5.0), 6, "korek", 300, 500, 2000.0)
        // bez korekty z tempa: opóźnienie z korka (300 s) w całości
        val a = NavSession.State(progress = pr, incidents = listOf(jam))
        assertEquals(600_000L + 300_000L, a.etaMs)
        // tempo już dodało 200 s: z korka dolicza się tylko reszta (100 s), a nie 300 s drugi raz
        val b = a.copy(etaPaceAdjustMs = 200_000L)
        assertEquals(600_000L + 100_000L, b.etaMs)
        // tempo większe od korka: nic ponad czas z tempa
        assertEquals(600_000L, a.copy(etaPaceAdjustMs = 400_000L).etaMs)
    }
}
