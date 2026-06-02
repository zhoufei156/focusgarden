package com.dandai.aigenerator.data.repository

import com.dandai.aigenerator.core.result.AppResult
import com.dandai.aigenerator.domain.model.ApiProvider
import com.dandai.aigenerator.domain.model.AppConfigSnapshot
import com.dandai.aigenerator.domain.model.DefaultGenerationSettings
import com.dandai.aigenerator.domain.model.DeleteConfigResult
import com.dandai.aigenerator.domain.model.DeleteProviderConfigRequest
import com.dandai.aigenerator.domain.model.ProviderConfigSnapshot
import com.dandai.aigenerator.domain.model.ReadAppConfigRequest
import com.dandai.aigenerator.domain.model.SaveConfigResult
import com.dandai.aigenerator.domain.model.SaveDeepSeekConfigRequest
import com.dandai.aigenerator.domain.model.SaveOpenAIImageConfigRequest
import com.dandai.aigenerator.domain.repository.ConfigRepository
import com.dandai.aigenerator.domain.repository.SecureKeyRepository

class DefaultConfigRepository(
    private val secureKeyRepository: SecureKeyRepository
) : ConfigRepository {
    override suspend fun readConfig(request: ReadAppConfigRequest): AppResult<AppConfigSnapshot> {
        val deepSeekKey = secureKeyRepository.readApiKey(ApiProvider.DEEPSEEK)
        val openAIKey = secureKeyRepository.readApiKey(ApiProvider.OPENAI_IMAGE)

        return AppResult.Success(
            AppConfigSnapshot(
                deepSeekConfig = ProviderConfigSnapshot(
                    provider = ApiProvider.DEEPSEEK,
                    configured = deepSeekKey.hasValue(),
                    apiKeyMasked = deepSeekKey.maskedValue()
                ),
                openAIImageConfig = ProviderConfigSnapshot(
                    provider = ApiProvider.OPENAI_IMAGE,
                    configured = openAIKey.hasValue(),
                    apiKeyMasked = openAIKey.maskedValue(),
                    modelDisplayName = "OpenAI Image"
                ),
                defaultGenerationSettings = DefaultGenerationSettings()
            )
        )
    }

    override suspend fun saveDeepSeekConfig(request: SaveDeepSeekConfigRequest): AppResult<SaveConfigResult> {
        val masked = request.apiKeyPlainText?.let { apiKey ->
            when (val saveResult = secureKeyRepository.saveApiKey(ApiProvider.DEEPSEEK, apiKey)) {
                is AppResult.Failure -> return saveResult
                is AppResult.Success -> secureKeyRepository.maskApiKey(apiKey)
            }
        }.orEmpty()
        return AppResult.Success(
            SaveConfigResult(ApiProvider.DEEPSEEK, configured = masked.isNotBlank(), apiKeyMasked = masked, updatedAt = System.currentTimeMillis())
        )
    }

    override suspend fun saveOpenAIImageConfig(request: SaveOpenAIImageConfigRequest): AppResult<SaveConfigResult> {
        val masked = request.apiKeyPlainText?.let { apiKey ->
            when (val saveResult = secureKeyRepository.saveApiKey(ApiProvider.OPENAI_IMAGE, apiKey)) {
                is AppResult.Failure -> return saveResult
                is AppResult.Success -> secureKeyRepository.maskApiKey(apiKey)
            }
        }.orEmpty()
        return AppResult.Success(
            SaveConfigResult(ApiProvider.OPENAI_IMAGE, configured = masked.isNotBlank(), apiKeyMasked = masked, updatedAt = System.currentTimeMillis())
        )
    }

    override suspend fun deleteProviderConfig(request: DeleteProviderConfigRequest): AppResult<DeleteConfigResult> {
        if (request.confirm) {
            when (val deleteResult = secureKeyRepository.deleteApiKey(request.provider)) {
                is AppResult.Failure -> return deleteResult
                is AppResult.Success -> Unit
            }
        }
        return AppResult.Success(
            DeleteConfigResult(request.provider, deleted = request.confirm, deletedAt = System.currentTimeMillis())
        )
    }

    private fun AppResult<String?>.hasValue(): Boolean =
        this is AppResult.Success && data.isNullOrBlank().not()

    private fun AppResult<String?>.maskedValue(): String? =
        if (this is AppResult.Success && data.isNullOrBlank().not()) {
            secureKeyRepository.maskApiKey(data.orEmpty())
        } else {
            null
        }
}
