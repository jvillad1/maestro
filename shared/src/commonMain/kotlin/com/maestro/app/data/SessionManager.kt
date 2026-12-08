package com.maestro.app.data

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.russhwolf.settings.Settings
import com.russhwolf.settings.set

// Las mismas claves que usaba `TokenStorage`: en iPhone (`NSUserDefaults`) y en la web (`localStorage`)
// `Settings()` lee el mismo almacén de antes, así que nadie pierde la sesión con el cambio. En Android sí
// cambia el almacén (de DataStore a las SharedPreferences por defecto): ahí toca entrar una vez más.
private const val KEY_TOKEN = "maestro_token"
private const val KEY_NAME = "maestro_user_name"
private const val KEY_USER_ID = "maestro_user_id"

/**
 * La sesión guardada en el aparato, con multiplatform-settings (como el `SessionManager` de Movi). Reemplaza
 * a `TokenStorage` (DataStore en Android, `NSUserDefaults` en iPhone y `localStorage` en la web).
 *
 * [loggedIn] es estado de Compose: `App` lo mira para volver a la entrada cuando la sesión se cierra.
 */
object SessionManager {
    // Diferido y en `runCatching`, como en Movi: `Settings()` puede fallar al construirse (una JVM sin
    // almacenamiento, el de la web bloqueado) y leer la sesión no puede tumbar el arranque.
    private val settings: Settings? by lazy { runCatching { Settings() }.getOrNull() }

    private fun leer(key: String): String? = runCatching { settings?.getStringOrNull(key) }.getOrNull()

    private fun guardar(key: String, value: String?) {
        runCatching {
            val s = settings ?: return
            if (value == null) s.remove(key) else s[key] = value
        }
    }

    var loggedIn: Boolean by mutableStateOf(!leer(KEY_TOKEN).isNullOrBlank())
        private set

    val token: String? get() = leer(KEY_TOKEN)

    val userName: String? get() = leer(KEY_NAME)

    val userId: Long? get() = leer(KEY_USER_ID)?.toLongOrNull()

    /** Guarda la sesión que devolvió el servidor al entrar o al crear la cuenta. */
    fun iniciar(token: String, userId: Long, userName: String) {
        guardar(KEY_TOKEN, token)
        guardar(KEY_USER_ID, userId.toString())
        guardar(KEY_NAME, userName)
        loggedIn = true
    }

    /** Cierra la sesión: borra el token, el nombre y el id. */
    fun clear() {
        guardar(KEY_TOKEN, null)
        guardar(KEY_NAME, null)
        guardar(KEY_USER_ID, null)
        loggedIn = false
    }
}
