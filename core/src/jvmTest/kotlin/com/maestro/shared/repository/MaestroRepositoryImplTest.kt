package com.maestro.shared.repository

import com.maestro.shared.dto.ClassEntryRequest
import com.maestro.shared.model.ClassEntry
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.HttpRequestData
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.content.TextContent
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Lo que pide el repositorio remoto, que se mudó de :shared (`ApiClient`) a :core. */
class MaestroRepositoryImplTest {
    private val pedidos = mutableListOf<HttpRequestData>()

    private fun repo(respuesta: String): MaestroRepositoryImpl {
        val engine = MockEngine { request ->
            pedidos += request
            respond(respuesta, headers = headersOf(HttpHeaders.ContentType, "application/json"))
        }
        val client = HttpClient(engine) {
            install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) }
        }
        return MaestroRepositoryImpl(client, "https://maestro.test")
    }

    @Test
    fun `las clases del mes van con el mes en la consulta`() = runBlocking {
        val clases = repo("""[{"id":"c1","studentId":"s1","date":"2026-12-08","topic":"Escalas","paid":true}]""")
            .getClasses("2026-12")

        assertEquals(listOf("c1"), clases.map(ClassEntry::id))
        val pedido = pedidos.single()
        assertEquals(HttpMethod.Get, pedido.method)
        assertEquals("/api/classes", pedido.url.encodedPath)
        assertEquals("2026-12", pedido.url.parameters["month"])
    }

    @Test
    fun `crear una clase manda el JSON con el id del cliente`() = runBlocking {
        repo("""{"id":"c1","studentId":"s1","date":"2026-12-08","topic":"Escalas","paid":false}""")
            .createClass(ClassEntryRequest("s1", "2026-12-08", "Escalas", paid = false, id = "c1"))

        val pedido = pedidos.single()
        assertEquals(HttpMethod.Post, pedido.method)
        assertEquals("/api/classes", pedido.url.encodedPath)
        val cuerpo = (pedido.body as TextContent).text
        assertTrue(""""id":"c1"""" in cuerpo, cuerpo)
    }

    @Test
    fun `borrar va por DELETE con el id en la ruta`() = runBlocking {
        repo("").deleteStudent("s9")

        val pedido = pedidos.single()
        assertEquals(HttpMethod.Delete, pedido.method)
        assertEquals("/api/students/s9", pedido.url.encodedPath)
    }
}
