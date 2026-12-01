package com.MapZ.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

class UserErrorsTest {
    @Test fun noInternet_isTranslated() {
        val t = userErrorText(UnknownHostException("Unable to resolve host \"x\""), "Błąd")
        assertTrue(t.startsWith("Brak połączenia"))
    }

    @Test fun timeout_isTranslated() {
        assertTrue(userErrorText(SocketTimeoutException("timeout"), "Błąd").contains("nie odpowiada"))
    }

    @Test fun tomtomCode_isNotShownRaw() {
        val t = userErrorText(TomTomHttpException(403), "Błąd")
        assertTrue("403" !in t)
    }

    @Test fun polishServerMessage_staysUntouched() {
        val m = "Serwer nie odpowiada poprawnie (kod 502). Sprawdź, czy serwer działa."
        assertEquals(m, userErrorText(IllegalStateException(m), "Błąd"))
    }

    @Test fun technicalEnglish_fallsBack() {
        assertEquals("Błąd", userErrorText(IllegalStateException("java.lang.IllegalStateException: unexpected end of stream"), "Błąd"))
    }

    @Test fun nullMessage_usesFallback() {
        assertEquals("Błąd", userErrorText(IllegalStateException(), "Błąd"))
    }

    @Test fun ioWithoutMessage_isConnectionProblem() {
        assertTrue(userErrorText(IOException(), "Błąd").startsWith("Problem z połączeniem"))
    }
}
