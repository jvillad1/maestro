package com.maestro.app.data

import com.maestro.app.AppContextHolder
import com.maestro.shared.db.MaestroDatabase
import com.maestro.shared.db.createAndroidDriver
import com.maestro.shared.repository.LocalRepository
import com.maestro.shared.repository.MaestroRepository
import com.maestro.shared.repository.MaestroRepositoryImpl
import com.maestro.shared.repository.SyncEngine

actual fun createRepository(remote: MaestroRepositoryImpl): MaestroRepository {
    val db = MaestroDatabase(createAndroidDriver(AppContextHolder.context))
    val userId = { SessionManager.userId ?: 0L }
    SyncEngine(db, remote, userId).start()
    return LocalRepository(db, remote, userId)
}
