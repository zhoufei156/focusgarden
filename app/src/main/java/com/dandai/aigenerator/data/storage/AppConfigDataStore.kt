package com.dandai.aigenerator.data.storage

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.appConfigDataStore by preferencesDataStore(name = "app_config")

class AppConfigDataStore(private val context: Context) {
    fun readString(key: Preferences.Key<String>): Flow<String?> =
        context.appConfigDataStore.data.map { preferences -> preferences[key] }

    fun readInt(key: Preferences.Key<Int>): Flow<Int?> =
        context.appConfigDataStore.data.map { preferences -> preferences[key] }

    fun readLong(key: Preferences.Key<Long>): Flow<Long?> =
        context.appConfigDataStore.data.map { preferences -> preferences[key] }

    fun readBoolean(key: Preferences.Key<Boolean>): Flow<Boolean?> =
        context.appConfigDataStore.data.map { preferences -> preferences[key] }

    suspend fun saveString(key: Preferences.Key<String>, value: String) {
        context.appConfigDataStore.edit { preferences -> preferences[key] = value }
    }

    suspend fun saveInt(key: Preferences.Key<Int>, value: Int) {
        context.appConfigDataStore.edit { preferences -> preferences[key] = value }
    }

    suspend fun saveLong(key: Preferences.Key<Long>, value: Long) {
        context.appConfigDataStore.edit { preferences -> preferences[key] = value }
    }

    suspend fun saveBoolean(key: Preferences.Key<Boolean>, value: Boolean) {
        context.appConfigDataStore.edit { preferences -> preferences[key] = value }
    }

    suspend fun remove(key: Preferences.Key<*>) {
        context.appConfigDataStore.edit { preferences -> preferences.remove(key) }
    }

    object Keys {
        val DeepSeekApiKeyMasked = stringPreferencesKey("deepseek_api_key_masked")
        val DeepSeekBaseUrl = stringPreferencesKey("deepseek_base_url")
        val DeepSeekModel = stringPreferencesKey("deepseek_model")
        val DeepSeekModelDisplayName = stringPreferencesKey("deepseek_model_display_name")
        val DeepSeekValidationStatus = stringPreferencesKey("deepseek_validation_status")
        val DeepSeekValidationMessage = stringPreferencesKey("deepseek_validation_message")
        val DeepSeekUpdatedAt = longPreferencesKey("deepseek_updated_at")

        val OpenAIImageApiKeyMasked = stringPreferencesKey("openai_image_api_key_masked")
        val OpenAIBaseUrl = stringPreferencesKey("openai_base_url")
        val OpenAIImageModel = stringPreferencesKey("openai_image_model")
        val OpenAIImageModelDisplayName = stringPreferencesKey("openai_image_model_display_name")
        val OpenAIImageValidationStatus = stringPreferencesKey("openai_image_validation_status")
        val OpenAIImageValidationMessage = stringPreferencesKey("openai_image_validation_message")
        val OpenAIImageUpdatedAt = longPreferencesKey("openai_image_updated_at")

        val DefaultStyle = stringPreferencesKey("default_style")
        val DefaultImageSize = stringPreferencesKey("default_image_size")
        val DefaultImageCount = intPreferencesKey("default_image_count")
        val DefaultPromptLanguage = stringPreferencesKey("default_prompt_language")
        val HasHistory = booleanPreferencesKey("has_history")
    }
}
