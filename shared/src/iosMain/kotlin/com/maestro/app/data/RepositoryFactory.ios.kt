package com.maestro.app.data

import com.maestro.shared.db.MaestroDatabase
import com.maestro.shared.db.createIosDriver
import com.maestro.shared.repository.LocalRepository
import com.maestro.shared.repository.MaestroRepository
import com.maestro.shared.repository.MaestroRepositoryImpl
import com.maestro.shared.repository.SyncEngine

actual fun createRepository(remote: MaestroRepositoryImpl): MaestroRepository {
    val db = MaestroDatabase(createIosDriver())
    val userId = { SessionManager.userId ?: 0L }
    SyncEngine(db, remote, userId).start()
    return LocalRepository(db, remote, userId)
}
