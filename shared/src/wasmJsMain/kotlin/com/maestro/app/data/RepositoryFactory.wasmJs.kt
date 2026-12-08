package com.maestro.app.data

import com.maestro.shared.repository.MaestroRepository
import com.maestro.shared.repository.MaestroRepositoryImpl

actual fun createRepository(remote: MaestroRepositoryImpl): MaestroRepository = remote
