package com.dandai.aigenerator.domain.model

enum class ApiProvider {
    DEEPSEEK,
    OPENAI_IMAGE
}

data class SecureKeyRef(
    val provider: ApiProvider,
    val alias: String,
    val exists: Boolean,
    val updatedAt: Long? = null
)

enum class ValidationStatus {
    UNVALIDATED,
    VALIDATING,
    VALID,
    INVALID
}

data class ProviderConfig(
    val provider: ApiProvider,
    val apiKeySecureRef: SecureKeyRef,
    val apiKeyMasked: String,
    val baseUrl: String,
    val modelName: String,
    val modelDisplayName: String? = null,
    val lastValidationStatus: ValidationStatus = ValidationStatus.UNVALIDATED,
    val lastValidationMessage: String? = null,
    val createdAt: Long,
    val updatedAt: Long
)

data class ProviderConfigSnapshot(
    val provider: ApiProvider,
    val configured: Boolean = false,
    val apiKeyMasked: String? = null,
    val baseUrl: String? = null,
    val modelName: String? = null,
    val modelDisplayName: String? = null,
    val lastValidationStatus: ValidationStatus = ValidationStatus.UNVALIDATED,
    val lastValidationMessage: String? = null,
    val updatedAt: Long? = null
)

data class DefaultGenerationSettings(
    val defaultStyleId: String = "realistic_photo",
    val defaultImageSize: ImageSize = ImageSize.Square,
    val defaultImageCount: Int = 1,
    val defaultPromptLanguage: PromptLanguage = PromptLanguage.ENGLISH
)

data class AppConfigSnapshot(
    val deepSeekConfig: ProviderConfigSnapshot,
    val openAIImageConfig: ProviderConfigSnapshot,
    val defaultGenerationSettings: DefaultGenerationSettings,
    val hasHistory: Boolean = false
)
