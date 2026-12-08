package com.MapZ.app

import org.junit.Assert.assertFalse
import org.junit.Test

class CarTestModeTest {
    @Test fun carTestMode_isOffByDefault() {
        // świeża instalacja: bez wpisów Test i Diagnostyka w menu auta
        assertFalse(AppSettings().carTestMode)
    }
}
