package com.dandai.aigenerator.core.error

enum class ErrorProvider {
    LOCAL,
    SYSTEM,
    DEEPSEEK,
    OPENAI_IMAGE
}

data class AppError(
    val code: String,
    val message: String,
    val provider: ErrorProvider,
    val retryable: Boolean,
    val rawMessage: String? = null,
    val occurredAt: Long = System.currentTimeMillis()
)
