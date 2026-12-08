package com.maestro.app.network

import com.maestro.app.data.SessionManager
import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.http.HttpHeaders
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

/**
 * El cliente HTTP de la app, con el motor de cada plataforma (como el `createHttpClient` de Movi): Android
 * (`ktor-client-android`), Darwin en iPhone y JS en la web. Lo usa el `MaestroRepositoryImpl` de :core.
 */
expect fun createHttpClient(): HttpClient

/** Lo que comparte todo cliente de la app, aparte del motor: el JSON y el token de la sesión. */
internal fun HttpClientConfig<*>.configurarElClienteDeMaestro() {
    install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) }
    defaultRequest {
        SessionManager.token?.let { headers.append(HttpHeaders.Authorization, "Bearer $it") }
    }
}
