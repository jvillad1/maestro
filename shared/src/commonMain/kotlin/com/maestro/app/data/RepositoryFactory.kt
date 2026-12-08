package com.maestro.app.data

import com.maestro.shared.repository.MaestroRepository
import com.maestro.shared.repository.MaestroRepositoryImpl

/**
 * wasm: the server serves the app, so the repository is the remote one itself.
 * Android e iPhone: offline-first LocalRepository over SQLDelight + background SyncEngine.
 */
expect fun createRepository(remote: MaestroRepositoryImpl): MaestroRepository
