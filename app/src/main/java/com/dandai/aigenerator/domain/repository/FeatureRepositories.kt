package com.dandai.aigenerator.domain.repository

import com.dandai.aigenerator.core.result.AppResult
import com.dandai.aigenerator.domain.model.ClearHistoryRequest
import com.dandai.aigenerator.domain.model.ClearHistoryResult
import com.dandai.aigenerator.domain.model.ClearImageCacheRequest
import com.dandai.aigenerator.domain.model.ClearImageCacheResult
import com.dandai.aigenerator.domain.model.CopyPromptRequest
import com.dandai.aigenerator.domain.model.CopyPromptResult
import com.dandai.aigenerator.domain.model.CreateHistoryRequest
import com.dandai.aigenerator.domain.model.CreateHistoryResult
import com.dandai.aigenerator.domain.model.DeleteHistoryRequest
import com.dandai.aigenerator.domain.model.DeleteHistoryResult
import com.dandai.aigenerator.domain.model.HistoryDetailResult
import com.dandai.aigenerator.domain.model.HistoryListResult
import com.dandai.aigenerator.domain.model.ImageGenerateRequest
import com.dandai.aigenerator.domain.model.ImageGenerateResponse
import com.dandai.aigenerator.domain.model.PromptOptimizeRequest
import com.dandai.aigenerator.domain.model.PromptOptimizeResult
import com.dandai.aigenerator.domain.model.ReadHistoryDetailRequest
import com.dandai.aigenerator.domain.model.ReadHistoryListRequest
import com.dandai.aigenerator.domain.model.ReadStyleTemplatesRequest
import com.dandai.aigenerator.domain.model.SaveImageRequest
import com.dandai.aigenerator.domain.model.SaveImageResult
import com.dandai.aigenerator.domain.model.StyleTemplateListResult
import com.dandai.aigenerator.domain.model.UpdateHistoryRequest
import com.dandai.aigenerator.domain.model.UpdateHistoryResult
import com.dandai.aigenerator.domain.model.ValidateConfigResult
import com.dandai.aigenerator.domain.model.ValidateDeepSeekConfigRequest
import com.dandai.aigenerator.domain.model.ValidateOpenAIImageConfigRequest

interface ConfigValidationRepository {
    suspend fun validateDeepSeekConfig(request: ValidateDeepSeekConfigRequest): AppResult<ValidateConfigResult>
    suspend fun validateOpenAIImageConfig(request: ValidateOpenAIImageConfigRequest): AppResult<ValidateConfigResult>
}

interface PromptRepository {
    suspend fun optimizePrompt(request: PromptOptimizeRequest): AppResult<PromptOptimizeResult>
}

interface ImageGenerationRepository {
    suspend fun generateImages(request: ImageGenerateRequest): AppResult<ImageGenerateResponse>
}

interface HistoryRepository {
    suspend fun readHistoryList(request: ReadHistoryListRequest): AppResult<HistoryListResult>
    suspend fun readHistoryDetail(request: ReadHistoryDetailRequest): AppResult<HistoryDetailResult>
    suspend fun createHistory(request: CreateHistoryRequest): AppResult<CreateHistoryResult>
    suspend fun updateHistory(request: UpdateHistoryRequest): AppResult<UpdateHistoryResult>
    suspend fun deleteHistory(request: DeleteHistoryRequest): AppResult<DeleteHistoryResult>
    suspend fun clearHistory(request: ClearHistoryRequest): AppResult<ClearHistoryResult>
}

interface StyleTemplateRepository {
    suspend fun readTemplates(request: ReadStyleTemplatesRequest = ReadStyleTemplatesRequest()): AppResult<StyleTemplateListResult>
}

interface ImageStorageRepository {
    suspend fun saveImage(request: SaveImageRequest): AppResult<SaveImageResult>
    suspend fun clearImageCache(request: ClearImageCacheRequest): AppResult<ClearImageCacheResult>
}

interface ClipboardService {
    fun copyPrompt(request: CopyPromptRequest): AppResult<CopyPromptResult>
}
