package com.js.smartvolt.asiste.data.remote

object ApiConfig {
    /**
     * Emulador: 10.0.2.2 apunta al localhost de tu PC.
     * Teléfono físico: usa la IP LAN de tu PC, por ejemplo http://192.168.1.50:9001/
     * USB + adb reverse: http://127.0.0.1:9001/
     *
     *  ¡Siempre debe terminar en "/"!
     */
     const val BASE_URL = " https://asistesv-production.up.railway.app/"
}