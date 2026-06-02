package com.dandai.aigenerator.data.storage

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.dandai.aigenerator.core.error.ErrorMapper
import com.dandai.aigenerator.core.result.AppResult
import com.dandai.aigenerator.domain.model.ApiProvider
import com.dandai.aigenerator.domain.model.SecureKeyRef
import com.dandai.aigenerator.domain.repository.SecureKeyRepository

class AndroidSecureKeyRepository(context: Context) : SecureKeyRepository {
    private val errorMapper = ErrorMapper()
    private val preferences by lazy {
        val masterKey = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()

        EncryptedSharedPreferences.create(
            context,
            "secure_api_keys",
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    }

    override suspend fun saveApiKey(provider: ApiProvider, plainText: String): AppResult<SecureKeyRef> = runCatching {
        preferences.edit().putString(provider.keyName(), plainText).apply()
        provider.secureKeyRef(exists = true, updatedAt = System.currentTimeMillis())
    }.fold(
        onSuccess = { AppResult.Success(it) },
        onFailure = { AppResult.Failure(errorMapper.localStorageFailure(it.message)) }
    )

    override suspend fun readApiKey(provider: ApiProvider): AppResult<String?> = runCatching {
        preferences.getString(provider.keyName(), null)
    }.fold(
        onSuccess = { AppResult.Success(it) },
        onFailure = { AppResult.Failure(errorMapper.localStorageFailure(it.message)) }
    )

    override suspend fun readSecureKeyRef(provider: ApiProvider): AppResult<SecureKeyRef> = runCatching {
        val exists = preferences.contains(provider.keyName())
        provider.secureKeyRef(exists = exists, updatedAt = null)
    }.fold(
        onSuccess = { AppResult.Success(it) },
        onFailure = { AppResult.Failure(errorMapper.localStorageFailure(it.message)) }
    )

    override suspend fun deleteApiKey(provider: ApiProvider): AppResult<Unit> = runCatching {
        preferences.edit().remove(provider.keyName()).apply()
    }.fold(
        onSuccess = { AppResult.Success(Unit) },
        onFailure = { AppResult.Failure(errorMapper.localStorageFailure(it.message)) }
    )

    override fun maskApiKey(plainText: String): String {
        if (plainText.length <= 8) return "****"
        return plainText.take(3) + "****" + plainText.takeLast(4)
    }

    private fun ApiProvider.keyName(): String = when (this) {
        ApiProvider.DEEPSEEK -> "deepseek_api_key"
        ApiProvider.OPENAI_IMAGE -> "openai_image_api_key"
    }

    private fun ApiProvider.secureKeyRef(exists: Boolean, updatedAt: Long?): SecureKeyRef = SecureKeyRef(
        provider = this,
        alias = keyName(),
        exists = exists,
        updatedAt = updatedAt
    )
}
