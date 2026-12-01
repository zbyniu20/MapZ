package com.MapZ.app

import android.app.Application

/**
 * Klasa aplikacji: sesja nawigacji jest gotowa zawsze, także gdy proces startuje od usługi
 * (np. NavForegroundService po ubiciu procesu), a nie od MainActivity albo ekranu auta.
 * NavSession.init jest idempotentne, więc wywołania z MainActivity i MotoCarSession pozostają nieszkodliwe.
 */
class MapZApp : Application() {
    override fun onCreate() {
        super.onCreate()
        NavSession.init(this)
    }
}
