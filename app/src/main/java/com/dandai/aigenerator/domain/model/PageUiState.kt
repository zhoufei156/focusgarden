package com.dandai.aigenerator.domain.model

import com.dandai.aigenerator.core.error.AppError

data class PageUiState<T>(
    val loading: Boolean = false,
    val data: T? = null,
    val error: AppError? = null
)
