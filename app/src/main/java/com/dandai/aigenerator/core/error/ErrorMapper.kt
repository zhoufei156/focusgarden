package com.dandai.aigenerator.core.error

class ErrorMapper {
    fun fromCode(
        code: String,
        provider: ErrorProvider = providerFor(code),
        rawMessage: String? = null
    ): AppError = AppError(
        code = code,
        message = messageFor(code),
        provider = provider,
        retryable = retryableFor(code),
        rawMessage = rawMessage?.let(::sanitize)
    )

    fun localStorageFailure(rawMessage: String? = null): AppError =
        fromCode(ErrorCodes.LOCAL_STORAGE_FAILED, ErrorProvider.LOCAL, rawMessage)

    fun networkFailure(rawMessage: String? = null): AppError =
        fromCode(ErrorCodes.NETWORK_FAILED, ErrorProvider.SYSTEM, rawMessage)

    private fun messageFor(code: String): String = when (code) {
        ErrorCodes.CONFIG_DEEPSEEK_KEY_MISSING -> "请先配置 DeepSeek API Key"
        ErrorCodes.CONFIG_OPENAI_KEY_MISSING -> "请先配置 OpenAI Image API Key"
        ErrorCodes.CONFIG_BASE_URL_INVALID -> "Base URL 无法连接，请检查地址"
        ErrorCodes.AUTH_DEEPSEEK_KEY_INVALID -> "DeepSeek API Key 无效，请检查后重试"
        ErrorCodes.AUTH_OPENAI_KEY_INVALID -> "OpenAI Image API Key 无效，请检查后重试"
        ErrorCodes.MODEL_TEXT_INVALID -> "模型名称不可用，请检查配置"
        ErrorCodes.MODEL_IMAGE_INVALID -> "当前模型不可用，请检查生图模型配置"
        ErrorCodes.NETWORK_FAILED -> "网络连接失败，请稍后重试"
        ErrorCodes.REQUEST_TIMEOUT -> "请求超时，请稍后重试"
        ErrorCodes.PROMPT_INPUT_EMPTY -> "请输入图片描述"
        ErrorCodes.PROMPT_RESULT_EMPTY -> "优化结果为空，请重试"
        ErrorCodes.PROMPT_OPTIMIZE_FAILED -> "提示词优化失败，请检查网络或 API 配置"
        ErrorCodes.FINAL_PROMPT_EMPTY -> "请填写最终用于生图的提示词"
        ErrorCodes.IMAGE_SIZE_UNSUPPORTED -> "当前模型不支持所选图片尺寸"
        ErrorCodes.IMAGE_COUNT_EXCEEDED -> "当前模型不支持一次生成这么多图片"
        ErrorCodes.IMAGE_GENERATE_FAILED -> "图片生成失败，请检查 OpenAI Image API 配置"
        ErrorCodes.IMAGE_LOAD_FAILED -> "图片加载失败，请稍后重试"
        ErrorCodes.IMAGE_NOT_AVAILABLE -> "图片暂时无法显示"
        ErrorCodes.IMAGE_SAVE_FAILED -> "图片保存失败，请检查存储权限"
        ErrorCodes.HISTORY_NOT_FOUND -> "这条历史记录不存在或已被删除"
        ErrorCodes.HISTORY_READ_FAILED -> "历史记录读取失败"
        ErrorCodes.LOCAL_STORAGE_FAILED -> "本地数据保存失败，请稍后重试"
        ErrorCodes.CLIPBOARD_FAILED -> "提示词复制失败，请重试"
        else -> "操作失败，请稍后重试"
    }

    private fun retryableFor(code: String): Boolean = when (code) {
        ErrorCodes.NETWORK_FAILED,
        ErrorCodes.REQUEST_TIMEOUT,
        ErrorCodes.PROMPT_RESULT_EMPTY,
        ErrorCodes.PROMPT_OPTIMIZE_FAILED,
        ErrorCodes.IMAGE_GENERATE_FAILED,
        ErrorCodes.IMAGE_LOAD_FAILED,
        ErrorCodes.IMAGE_SAVE_FAILED,
        ErrorCodes.HISTORY_READ_FAILED,
        ErrorCodes.LOCAL_STORAGE_FAILED,
        ErrorCodes.CLIPBOARD_FAILED -> true
        else -> false
    }

    private fun providerFor(code: String): ErrorProvider = when (code) {
        ErrorCodes.CONFIG_DEEPSEEK_KEY_MISSING,
        ErrorCodes.AUTH_DEEPSEEK_KEY_INVALID,
        ErrorCodes.MODEL_TEXT_INVALID,
        ErrorCodes.PROMPT_RESULT_EMPTY,
        ErrorCodes.PROMPT_OPTIMIZE_FAILED -> ErrorProvider.DEEPSEEK
        ErrorCodes.CONFIG_OPENAI_KEY_MISSING,
        ErrorCodes.AUTH_OPENAI_KEY_INVALID,
        ErrorCodes.MODEL_IMAGE_INVALID,
        ErrorCodes.IMAGE_SIZE_UNSUPPORTED,
        ErrorCodes.IMAGE_COUNT_EXCEEDED,
        ErrorCodes.IMAGE_GENERATE_FAILED -> ErrorProvider.OPENAI_IMAGE
        ErrorCodes.IMAGE_LOAD_FAILED,
        ErrorCodes.IMAGE_NOT_AVAILABLE,
        ErrorCodes.IMAGE_SAVE_FAILED,
        ErrorCodes.CLIPBOARD_FAILED -> ErrorProvider.SYSTEM
        else -> ErrorProvider.LOCAL
    }

    private fun sanitize(value: String): String = value
        .replace(Regex("sk-[A-Za-z0-9_-]+"), "sk-****")
        .replace(Regex("Bearer\\s+\\S+"), "Bearer ****")
}
