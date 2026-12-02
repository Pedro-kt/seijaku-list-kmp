package com.yumedev.seijakulistkmp.features.tracking.domain.usecase

import com.yumedev.seijakulistkmp.core.domain.model.MediaType
import com.yumedev.seijakulistkmp.core.domain.model.Result
import com.yumedev.seijakulistkmp.features.tracking.domain.model.ImportProgress
import com.yumedev.seijakulistkmp.features.tracking.domain.model.ImportResult
import com.yumedev.seijakulistkmp.features.tracking.domain.repository.MalImportExportRepository

class ImportFromMALUseCase(
    private val repository: MalImportExportRepository
) {
    suspend operator fun invoke(
        xmlContent: String,
        mediaType: MediaType,
        onProgress: suspend (ImportProgress) -> Unit = {}
    ): Result<ImportResult> {
        return repository.importFromMAL(xmlContent, mediaType, onProgress)
    }
}
