package com.dandai.aigenerator.domain.model

import com.dandai.aigenerator.core.error.AppError

enum class HistorySort {
    DESC_BY_CREATED_AT
}

enum class PromptCopyType {
    CHINESE_PROMPT,
    ENGLISH_PROMPT,
    FINAL_PROMPT
}

data class ReadAppConfigRequest(val includeSecureStatus: Boolean = true)

data class SaveDeepSeekConfigRequest(
    val apiKeyPlainText: String?,
    val baseUrl: String,
    val textModel: String
)

data class SaveOpenAIImageConfigRequest(
    val apiKeyPlainText: String?,
    val baseUrl: String,
    val imageModel: String,
    val defaultImageSize: ImageSize,
    val defaultImageCount: Int
)

data class SaveConfigResult(
    val provider: ApiProvider,
    val configured: Boolean,
    val apiKeyMasked: String,
    val updatedAt: Long
)

data class DeleteProviderConfigRequest(
    val provider: ApiProvider,
    val confirm: Boolean
)

data class DeleteConfigResult(
    val provider: ApiProvider,
    val deleted: Boolean,
    val deletedAt: Long
)

data class ValidateDeepSeekConfigRequest(
    val baseUrl: String,
    val textModel: String,
    val apiKeySecureRef: SecureKeyRef
)

data class ValidateOpenAIImageConfigRequest(
    val baseUrl: String,
    val imageModel: String,
    val apiKeySecureRef: SecureKeyRef
)

data class ValidateConfigResult(
    val provider: ApiProvider,
    val valid: Boolean,
    val modelAvailable: Boolean,
    val message: String,
    val validatedAt: Long
)

data class PromptOptimizeRequest(
    val requestId: String,
    val rawInput: String,
    val styleId: String,
    val styleName: String,
    val imageSize: ImageSize? = null,
    val imageCount: Int? = null,
    val textModel: String,
    val baseUrl: String,
    val apiKeySecureRef: SecureKeyRef,
    val locale: String = "zh-CN"
)

data class ImageGenerateRequest(
    val requestId: String,
    val sourceHistoryId: String? = null,
    val finalPrompt: String,
    val finalPromptLanguage: PromptLanguage,
    val styleId: String,
    val styleName: String,
    val imageSize: ImageSize,
    val imageCount: Int,
    val imageModel: String,
    val baseUrl: String,
    val apiKeySecureRef: SecureKeyRef
)

data class ImageGenerateResponse(
    val requestId: String,
    val images: List<GeneratedImage>,
    val imageModel: String,
    val imageSize: ImageSize,
    val imageCount: Int,
    val createdAt: Long
)

data class ReadHistoryListRequest(
    val limit: Int,
    val offset: Int,
    val sort: HistorySort = HistorySort.DESC_BY_CREATED_AT
)

data class HistoryListResult(
    val items: List<GenerationHistorySummary>,
    val total: Int,
    val hasMore: Boolean
)

data class ReadHistoryDetailRequest(val historyId: String)

data class HistoryDetailResult(val history: GenerationHistory)

data class CreateHistoryRequest(
    val rawInput: String,
    val styleId: String,
    val styleName: String,
    val imageSize: ImageSize? = null,
    val imageCount: Int? = null,
    val status: GenerationTaskStatus,
    val createdAt: Long
)

data class CreateHistoryResult(
    val historyId: String,
    val created: Boolean
)

data class UpdateHistoryRequest(
    val historyId: String,
    val status: GenerationTaskStatus,
    val promptOptimizeResult: PromptOptimizeResult? = null,
    val finalPrompt: String? = null,
    val finalPromptLanguage: PromptLanguage? = null,
    val imageSize: ImageSize? = null,
    val imageCount: Int? = null,
    val images: List<GeneratedImage>? = null,
    val error: AppError? = null,
    val updatedAt: Long
)

data class UpdateHistoryResult(
    val historyId: String,
    val updated: Boolean,
    val status: GenerationTaskStatus
)

data class DeleteHistoryRequest(
    val historyId: String,
    val clearAppCacheIfUnused: Boolean,
    val confirm: Boolean
)

data class DeleteHistoryResult(
    val historyId: String,
    val deleted: Boolean,
    val galleryImageDeleted: Boolean = false
)

data class ClearHistoryRequest(
    val clearAppCacheIfUnused: Boolean,
    val confirm: Boolean
)

data class ClearHistoryResult(
    val cleared: Boolean,
    val clearedCount: Int,
    val galleryImagesDeleted: Boolean = false
)

data class ReadStyleTemplatesRequest(val enabledOnly: Boolean = true)

data class StyleTemplateListResult(val templates: List<StyleTemplate>)

data class SaveImageRequest(
    val historyId: String,
    val imageId: String,
    val sourceRemoteUrl: String? = null,
    val sourceAppCachePath: String? = null,
    val displayName: String? = null,
    val mimeType: String? = null
)

data class SaveImageResult(
    val imageId: String,
    val saved: Boolean,
    val galleryUri: String? = null,
    val savedAt: Long
)

data class CopyPromptRequest(
    val historyId: String? = null,
    val promptType: PromptCopyType,
    val text: String
)

data class CopyPromptResult(
    val copied: Boolean,
    val promptType: PromptCopyType,
    val copiedAt: Long
)

data class ClearImageCacheRequest(
    val historyId: String? = null,
    val onlyUnused: Boolean
)

data class ClearImageCacheResult(
    val cleared: Boolean,
    val clearedBytes: Long? = null
)
