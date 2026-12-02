package com.yumedev.seijakulistkmp.features.tracking.domain.repository

import com.yumedev.seijakulistkmp.core.domain.model.MediaType
import com.yumedev.seijakulistkmp.core.domain.model.Result
import com.yumedev.seijakulistkmp.features.tracking.domain.model.ExportResult
import com.yumedev.seijakulistkmp.features.tracking.domain.model.ImportProgress
import com.yumedev.seijakulistkmp.features.tracking.domain.model.ImportResult

interface MalImportExportRepository {

    suspend fun importFromMAL(
        xml: String,
        type: MediaType,
        onProgress: suspend (ImportProgress) -> Unit
    ): Result<ImportResult>

    suspend fun exportToMAL(type: MediaType): Result<ExportResult>
}
