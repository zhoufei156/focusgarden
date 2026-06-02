package com.dandai.aigenerator.domain.repository

import com.dandai.aigenerator.core.result.AppResult
import com.dandai.aigenerator.domain.model.ApiProvider
import com.dandai.aigenerator.domain.model.AppConfigSnapshot
import com.dandai.aigenerator.domain.model.DeleteConfigResult
import com.dandai.aigenerator.domain.model.DeleteProviderConfigRequest
import com.dandai.aigenerator.domain.model.ReadAppConfigRequest
import com.dandai.aigenerator.domain.model.SaveConfigResult
import com.dandai.aigenerator.domain.model.SaveDeepSeekConfigRequest
import com.dandai.aigenerator.domain.model.SaveOpenAIImageConfigRequest
import com.dandai.aigenerator.domain.model.SecureKeyRef

interface ConfigRepository {
    suspend fun readConfig(request: ReadAppConfigRequest = ReadAppConfigRequest()): AppResult<AppConfigSnapshot>
    suspend fun saveDeepSeekConfig(request: SaveDeepSeekConfigRequest): AppResult<SaveConfigResult>
    suspend fun saveOpenAIImageConfig(request: SaveOpenAIImageConfigRequest): AppResult<SaveConfigResult>
    suspend fun deleteProviderConfig(request: DeleteProviderConfigRequest): AppResult<DeleteConfigResult>
}

interface SecureKeyRepository {
    suspend fun saveApiKey(provider: ApiProvider, plainText: String): AppResult<SecureKeyRef>
    suspend fun readApiKey(provider: ApiProvider): AppResult<String?>
    suspend fun readSecureKeyRef(provider: ApiProvider): AppResult<SecureKeyRef>
    suspend fun deleteApiKey(provider: ApiProvider): AppResult<Unit>
    fun maskApiKey(plainText: String): String
}
