package com.maestro.shared.repository

import com.maestro.shared.dto.AuthResponse
import com.maestro.shared.dto.ClassEntryRequest
import com.maestro.shared.dto.EventRequest
import com.maestro.shared.dto.LoginRequest
import com.maestro.shared.dto.RegisterRequest
import com.maestro.shared.dto.StudentRequest
import com.maestro.shared.dto.TaskRequest
import com.maestro.shared.model.ClassEntry
import com.maestro.shared.model.Event
import com.maestro.shared.model.Student
import com.maestro.shared.model.Task
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType

/**
 * El repositorio contra el servidor (antes `ApiClient`, en :shared). Vive en :core como el
 * `WalletRepositoryImpl` de Movi: recibe el [HttpClient] ya armado por cada plataforma
 * (`createHttpClient()` en :shared), que pone el motor, el JSON y el token de la sesión.
 *
 * En la web es el repositorio de la app tal cual; en Android e iPhone es el `remote` de
 * [LocalRepository] y de [SyncEngine].
 */
class MaestroRepositoryImpl(
    private val client: HttpClient,
    private val baseUrl: String,
) : MaestroRepository {

    // Auth: solo en línea, fuera de [MaestroRepository].
    suspend fun login(req: LoginRequest): AuthResponse =
        client.post("$baseUrl/api/auth/login") { contentType(ContentType.Application.Json); setBody(req) }.body()

    suspend fun register(req: RegisterRequest): AuthResponse =
        client.post("$baseUrl/api/auth/register") { contentType(ContentType.Application.Json); setBody(req) }.body()

    // Students
    override suspend fun getStudents(): List<Student> =
        client.get("$baseUrl/api/students").body()

    override suspend fun createStudent(req: StudentRequest): Student =
        client.post("$baseUrl/api/students") { contentType(ContentType.Application.Json); setBody(req) }.body()

    override suspend fun updateStudent(id: String, req: StudentRequest): Student =
        client.put("$baseUrl/api/students/$id") { contentType(ContentType.Application.Json); setBody(req) }.body()

    override suspend fun deleteStudent(id: String) {
        client.delete("$baseUrl/api/students/$id")
    }

    // Classes
    override suspend fun getClasses(month: String?): List<ClassEntry> =
        client.get("$baseUrl/api/classes") { month?.let { parameter("month", it) } }.body()

    override suspend fun createClass(req: ClassEntryRequest): ClassEntry =
        client.post("$baseUrl/api/classes") { contentType(ContentType.Application.Json); setBody(req) }.body()

    override suspend fun updateClass(id: String, req: ClassEntryRequest): ClassEntry =
        client.put("$baseUrl/api/classes/$id") { contentType(ContentType.Application.Json); setBody(req) }.body()

    override suspend fun deleteClass(id: String) {
        client.delete("$baseUrl/api/classes/$id")
    }

    // Tasks
    override suspend fun getTasks(): List<Task> =
        client.get("$baseUrl/api/tasks").body()

    override suspend fun createTask(req: TaskRequest): Task =
        client.post("$baseUrl/api/tasks") { contentType(ContentType.Application.Json); setBody(req) }.body()

    override suspend fun updateTask(id: String, req: TaskRequest): Task =
        client.put("$baseUrl/api/tasks/$id") { contentType(ContentType.Application.Json); setBody(req) }.body()

    override suspend fun deleteTask(id: String) {
        client.delete("$baseUrl/api/tasks/$id")
    }

    // Events
    override suspend fun getEvents(): List<Event> =
        client.get("$baseUrl/api/events").body()

    override suspend fun createEvent(req: EventRequest): Event =
        client.post("$baseUrl/api/events") { contentType(ContentType.Application.Json); setBody(req) }.body()

    override suspend fun updateEvent(id: String, req: EventRequest): Event =
        client.put("$baseUrl/api/events/$id") { contentType(ContentType.Application.Json); setBody(req) }.body()

    override suspend fun deleteEvent(id: String) {
        client.delete("$baseUrl/api/events/$id")
    }
}
