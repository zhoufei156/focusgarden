package com.dandai.aigenerator.data.repository

import com.dandai.aigenerator.core.error.AppError
import com.dandai.aigenerator.core.error.ErrorCodes
import com.dandai.aigenerator.core.error.ErrorProvider
import com.dandai.aigenerator.core.result.AppResult
import com.dandai.aigenerator.domain.model.PromptOptimizeRequest
import com.dandai.aigenerator.domain.model.PromptOptimizeResult
import com.dandai.aigenerator.domain.model.ReadStyleTemplatesRequest
import com.dandai.aigenerator.domain.model.StyleTemplate
import com.dandai.aigenerator.domain.model.StyleTemplateListResult
import com.dandai.aigenerator.domain.repository.PromptRepository
import com.dandai.aigenerator.domain.repository.StyleTemplateRepository

class DefaultStyleTemplateRepository : StyleTemplateRepository {
    override suspend fun readTemplates(request: ReadStyleTemplatesRequest): AppResult<StyleTemplateListResult> {
        val templates = templates.filter { request.enabledOnly.not() || it.enabled }
        return AppResult.Success(StyleTemplateListResult(templates))
    }

    private val templates: List<StyleTemplate> = listOf(
        StyleTemplate("realistic_photo", "写实摄影", "真实光影与镜头质感", sortOrder = 0),
        StyleTemplate("cinematic", "电影感", "电影级构图与色彩", sortOrder = 1),
        StyleTemplate("anime", "二次元动漫", "动漫角色与场景表达", sortOrder = 2),
        StyleTemplate("chinese_illustration", "国风插画", "东方审美与插画质感", sortOrder = 3),
        StyleTemplate("product", "电商产品图", "干净背景与商品表现", sortOrder = 4),
        StyleTemplate("portrait", "人像写真", "人物神态与摄影棚质感", sortOrder = 5),
        StyleTemplate("minimal_poster", "极简海报", "留白、版式与视觉焦点", sortOrder = 6),
        StyleTemplate("three_d_render", "3D 渲染", "三维材质、体积和灯光", sortOrder = 7),
        StyleTemplate("cyberpunk", "赛博朋克", "霓虹、未来城市与高反差色彩", sortOrder = 8),
        StyleTemplate("logo_icon", "Logo / 图标", "简洁符号化图形", sortOrder = 9)
    )
}

class NotImplementedPromptRepository : PromptRepository {
    override suspend fun optimizePrompt(request: PromptOptimizeRequest): AppResult<PromptOptimizeResult> = AppResult.Failure(
        AppError(
            code = ErrorCodes.PROMPT_OPTIMIZE_FAILED,
            message = "提示词优化功能将在后续阶段接入",
            provider = ErrorProvider.DEEPSEEK,
            retryable = false
        )
    )
}
