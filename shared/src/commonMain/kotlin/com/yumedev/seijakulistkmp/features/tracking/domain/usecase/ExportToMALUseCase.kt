package com.yumedev.seijakulistkmp.features.tracking.domain.usecase

import com.yumedev.seijakulistkmp.core.domain.model.MediaType
import com.yumedev.seijakulistkmp.core.domain.model.Result
import com.yumedev.seijakulistkmp.features.tracking.domain.model.ExportResult
import com.yumedev.seijakulistkmp.features.tracking.domain.repository.MalImportExportRepository

class ExportToMALUseCase(
    private val repository: MalImportExportRepository
) {
    suspend operator fun invoke(mediaType: MediaType): Result<ExportResult> {
        return repository.exportToMAL(mediaType)
    }
}
