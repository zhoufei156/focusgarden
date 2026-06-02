package com.dandai.aigenerator.domain.model

enum class ImageSize(
    val id: String,
    val label: String,
    val width: Int,
    val height: Int,
    val providerValue: String
) {
    Square("square", "正方形", 1024, 1024, "1024x1024"),
    Portrait("portrait", "竖图", 1024, 1536, "1024x1536"),
    Landscape("landscape", "横图", 1536, 1024, "1536x1024")
}

enum class PromptLanguage {
    CHINESE,
    ENGLISH
}

data class StyleTemplate(
    val id: String,
    val name: String,
    val description: String,
    val promptHints: List<String> = emptyList(),
    val compositionHints: List<String> = emptyList(),
    val lightingHints: List<String> = emptyList(),
    val enabled: Boolean = true,
    val sortOrder: Int = 0
)

data class PromptOptimizeResult(
    val requestId: String,
    val chinesePrompt: String,
    val englishPrompt: String,
    val styleDescription: String,
    val subject: String,
    val background: String,
    val composition: String,
    val lightingAndColor: String,
    val extraKeywords: List<String> = emptyList(),
    val textModel: String,
    val createdAt: Long
)
