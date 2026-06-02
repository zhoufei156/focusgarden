package com.dandai.aigenerator.domain.model

data class GeneratedImage(
    val imageId: String,
    val remoteUrl: String? = null,
    val base64DataRef: String? = null,
    val appCachePath: String? = null,
    val galleryUri: String? = null,
    val mimeType: String? = null,
    val width: Int? = null,
    val height: Int? = null,
    val savedToGallery: Boolean = false,
    val createdAt: Long
)

enum class GenerationTaskStatus {
    OPTIMIZING,
    OPTIMIZE_FAILED,
    WAITING_EDIT,
    WAITING_GENERATE,
    GENERATING,
    GENERATE_FAILED,
    GENERATED
}

data class GenerationHistorySummary(
    val id: String,
    val rawInput: String,
    val styleName: String,
    val finalPrompt: String? = null,
    val imageSize: ImageSize? = null,
    val imageCount: Int? = null,
    val firstImage: GeneratedImage? = null,
    val status: GenerationTaskStatus,
    val errorMessage: String? = null,
    val createdAt: Long,
    val updatedAt: Long
)

data class GenerationHistory(
    val id: String,
    val rawInput: String,
    val styleId: String,
    val styleName: String,
    val chinesePrompt: String? = null,
    val englishPrompt: String? = null,
    val promptOptimizeResult: PromptOptimizeResult? = null,
    val finalPrompt: String? = null,
    val finalPromptLanguage: PromptLanguage? = PromptLanguage.ENGLISH,
    val imageSize: ImageSize? = null,
    val imageCount: Int? = null,
    val imageModel: String? = null,
    val textModel: String? = null,
    val images: List<GeneratedImage> = emptyList(),
    val status: GenerationTaskStatus,
    val errorCode: String? = null,
    val errorMessage: String? = null,
    val sourceHistoryId: String? = null,
    val createdAt: Long,
    val updatedAt: Long
)
