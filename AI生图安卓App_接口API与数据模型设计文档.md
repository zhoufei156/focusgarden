# AI 生图安卓 App 接口/API 与数据模型设计文档

## 1. 文档目的

本文档用于指导 Android 开发智能体实现 AI 生图助手 Android App 第一版 MVP 的接口层、数据层、安全存储、本地缓存和页面数据依赖。

本文档基于以下已修订文档生成：

- AI 生图安卓 App 项目需求文档 PRD
- AI 生图安卓 App 项目流程管理框架
- AI 生图安卓 App UI 设计文档

## 2. MVP 边界

第一版包含：

- 中文文本输入。
- DeepSeek 提示词优化。
- 中英双语提示词展示和编辑。
- OpenAI Image API 图片生成。
- 风格、尺寸、数量等基础参数。
- DeepSeek 和 OpenAI Image API 配置。
- 配置验证。
- 本地历史记录。
- 图片预览、复制提示词、重新生成、删除记录。
- 用户主动保存图片到系统相册或用户可见目录。
- API Key 本地加密保存。

第一版不包含：

- 账号系统。
- 登录/注册。
- 云同步。
- 付费订阅。
- 内置平台 API Key。
- 语音录入和语音识别。
- 图片用途或模板选择入口。
- 图生图。
- 局部重绘。
- Stable Diffusion WebUI / ComfyUI 接入。

## 3. 接口/API 分类

本项目第一版没有自建后端接口。Android 端需要封装三类接口：

| 类型 | 说明 | 示例 |
| --- | --- | --- |
| 外部模型 API | 调用用户配置的 DeepSeek 和 OpenAI Image API | 提示词优化、图片生成、配置验证 |
| 本地数据接口 | Android 本地配置、历史记录、模板和缓存读写 | 保存配置、读取历史、删除记录 |
| 系统能力接口 | Android 系统能力调用 | 保存图片、复制提示词、写入相册 |

## 4. 通用结果结构

Android 端建议所有 Repository/UseCase 输出统一结果结构，方便 UI 处理加载、成功、失败状态。

```text
Result<T>
- success: Boolean
- data: T?
- error: AppError?
```

```text
AppError
- code: String
- message: String
- provider: ErrorProvider
- retryable: Boolean
- rawMessage: String?
- occurredAt: Long
```

```text
ErrorProvider
- LOCAL
- SYSTEM
- DEEPSEEK
- OPENAI_IMAGE
```

安全要求：

- `rawMessage` 不得包含完整 API Key。
- 不记录完整 Authorization Header。
- 不把用户 API Key 写入历史记录、日志或崩溃上报。

## 5. 错误码总表

| 错误码 | 中文文案 | 适用范围 | 是否可重试 |
| --- | --- | --- | --- |
| CONFIG_DEEPSEEK_KEY_MISSING | 请先配置 DeepSeek API Key | 提示词优化、DeepSeek 验证配置 | 否 |
| CONFIG_OPENAI_KEY_MISSING | 请先配置 OpenAI Image API Key | 图片生成、OpenAI 验证配置 | 否 |
| CONFIG_BASE_URL_INVALID | Base URL 无法连接，请检查地址 | DeepSeek、OpenAI | 否 |
| AUTH_DEEPSEEK_KEY_INVALID | DeepSeek API Key 无效，请检查后重试 | DeepSeek | 否 |
| AUTH_OPENAI_KEY_INVALID | OpenAI Image API Key 无效，请检查后重试 | OpenAI | 否 |
| MODEL_TEXT_INVALID | 模型名称不可用，请检查配置 | DeepSeek | 否 |
| MODEL_IMAGE_INVALID | 当前模型不可用，请检查生图模型配置 | OpenAI | 否 |
| NETWORK_FAILED | 网络连接失败，请稍后重试 | 外部 API | 是 |
| REQUEST_TIMEOUT | 请求超时，请稍后重试 | 外部 API | 是 |
| PROMPT_INPUT_EMPTY | 请输入图片描述 | 首页输入 | 否 |
| PROMPT_RESULT_EMPTY | 优化结果为空，请重试 | DeepSeek | 是 |
| PROMPT_OPTIMIZE_FAILED | 提示词优化失败，请检查网络或 API 配置 | DeepSeek | 是 |
| FINAL_PROMPT_EMPTY | 请填写最终用于生图的提示词 | 提示词编辑页 | 否 |
| IMAGE_SIZE_UNSUPPORTED | 当前模型不支持所选图片尺寸 | OpenAI | 否 |
| IMAGE_COUNT_EXCEEDED | 当前模型不支持一次生成这么多图片 | OpenAI | 否 |
| IMAGE_GENERATE_FAILED | 图片生成失败，请检查 OpenAI Image API 配置 | OpenAI | 是 |
| IMAGE_LOAD_FAILED | 图片加载失败，请稍后重试 | 图片预览 | 是 |
| IMAGE_NOT_AVAILABLE | 图片暂时无法显示 | 图片预览、保存 | 否 |
| IMAGE_SAVE_FAILED | 图片保存失败，请检查存储权限 | 系统保存 | 是 |
| HISTORY_NOT_FOUND | 这条历史记录不存在或已被删除 | 历史详情 | 否 |
| HISTORY_READ_FAILED | 历史记录读取失败 | 历史详情 | 是 |
| LOCAL_STORAGE_FAILED | 本地数据保存失败，请稍后重试 | 本地存储 | 是 |
| CLIPBOARD_FAILED | 提示词复制失败，请重试 | 剪贴板 | 是 |

## 6. 接口/API 清单

| 编号 | 接口名称 | 类型 | 触发页面 | 作用 |
| --- | --- | --- | --- | --- |
| API-01 | 读取本地配置 | 本地 | 启动、首页、设置页 | 获取 API 配置、默认参数、掩码 Key |
| API-02 | 保存 DeepSeek 配置 | 本地 | 设置页 | 保存 DeepSeek API Key、Base URL、文本模型 |
| API-03 | 保存 OpenAI Image 配置 | 本地 | 设置页 | 保存 OpenAI API Key、Base URL、生图模型、默认参数 |
| API-04 | 删除 DeepSeek 配置 | 本地 | 设置页 | 清理 DeepSeek 配置和加密 Key |
| API-05 | 删除 OpenAI Image 配置 | 本地 | 设置页 | 清理 OpenAI 配置和加密 Key |
| API-06 | 验证 DeepSeek 配置 | 外部 API | 设置页 | 验证 Key、Base URL、模型可用性 |
| API-07 | 验证 OpenAI Image 配置 | 外部 API | 设置页 | 验证 Key、Base URL、模型可用性，不生成测试图 |
| API-08 | 优化提示词 | 外部 API | 首页 | 调用 DeepSeek 生成中英双语结构化提示词 |
| API-09 | 生成图片 | 外部 API | 提示词编辑页、重新生成 | 调用 OpenAI Image API 生成图片 |
| API-10 | 读取历史列表 | 本地 | 首页 | 按时间读取历史任务 |
| API-11 | 读取历史详情 | 本地 | 历史详情页、图片预览页 | 读取单条完整记录 |
| API-12 | 新增历史记录 | 本地 | 首页发送、优化开始 | 创建任务记录 |
| API-13 | 更新历史记录 | 本地 | 优化完成、编辑确认、生成完成/失败 | 更新提示词、参数、状态、图片 |
| API-14 | 删除单条历史记录 | 本地 | 首页、详情页、预览页 | 删除应用内历史记录 |
| API-15 | 清空历史记录 | 本地 | 设置页 | 删除全部应用内历史记录 |
| API-16 | 读取风格模板 | 本地静态数据 | 首页、编辑页、设置页 | 获取内置风格模板 |
| API-17 | 保存图片到系统相册或用户可见目录 | 系统能力 | 图片预览页、结果卡片 | 用户主动保存图片 |
| API-18 | 复制提示词 | 系统能力 | 首页、详情页、预览页 | 复制中文/英文/最终提示词 |
| API-19 | 清理应用内部图片缓存 | 本地 | 删除记录、缓存维护 | 清理应用内部缓存，不删除相册图片 |

## 7. 详细接口设计

### 7.1 API-01 读取本地配置

用途：启动、首页顶部栏、设置页、生成前校验。

请求参数：

```text
ReadAppConfigRequest
- includeSecureStatus: Boolean
```

响应结构：

```text
AppConfigSnapshot
- deepSeekConfig: ProviderConfigSnapshot
- openAIImageConfig: ProviderConfigSnapshot
- defaultGenerationSettings: DefaultGenerationSettings
- hasHistory: Boolean
```

```text
ProviderConfigSnapshot
- provider: ApiProvider
- configured: Boolean
- apiKeyMasked: String?
- baseUrl: String?
- modelName: String?
- modelDisplayName: String?
- lastValidationStatus: ValidationStatus
- lastValidationMessage: String?
- updatedAt: Long?
```

错误码：`LOCAL_STORAGE_FAILED`。

### 7.2 API-02 保存 DeepSeek 配置

请求参数：

```text
SaveDeepSeekConfigRequest
- apiKeyPlainText: String?
- baseUrl: String
- textModel: String
```

说明：

- `apiKeyPlainText` 只允许从设置页输入流入安全存储。
- 若用户未修改 API Key，可只更新 Base URL 和模型。
- UI 层不应持有保存后的明文 Key。

响应结构：

```text
SaveConfigResult
- provider: DEEPSEEK
- configured: Boolean
- apiKeyMasked: String
- updatedAt: Long
```

错误码：`LOCAL_STORAGE_FAILED`。

### 7.3 API-03 保存 OpenAI Image 配置

请求参数：

```text
SaveOpenAIImageConfigRequest
- apiKeyPlainText: String?
- baseUrl: String
- imageModel: String
- defaultImageSize: ImageSize
- defaultImageCount: Int
```

响应结构：

```text
SaveConfigResult
- provider: OPENAI_IMAGE
- configured: Boolean
- apiKeyMasked: String
- updatedAt: Long
```

错误码：`LOCAL_STORAGE_FAILED`。

### 7.4 API-04 删除 DeepSeek 配置

请求参数：

```text
DeleteProviderConfigRequest
- provider: DEEPSEEK
- confirm: Boolean
```

响应结构：

```text
DeleteConfigResult
- provider: DEEPSEEK
- deleted: Boolean
- deletedAt: Long
```

错误码：`LOCAL_STORAGE_FAILED`。

### 7.5 API-05 删除 OpenAI Image 配置

请求参数：

```text
DeleteProviderConfigRequest
- provider: OPENAI_IMAGE
- confirm: Boolean
```

响应结构：

```text
DeleteConfigResult
- provider: OPENAI_IMAGE
- deleted: Boolean
- deletedAt: Long
```

错误码：`LOCAL_STORAGE_FAILED`。

### 7.6 API-06 验证 DeepSeek 配置

用途：设置页点击“验证配置”。

请求参数：

```text
ValidateDeepSeekConfigRequest
- baseUrl: String
- textModel: String
- apiKeySecureRef: SecureKeyRef
```

调用方式：

- 使用用户配置的 Base URL。
- 使用用户配置的文本模型。
- 发起轻量文本请求，验证 Key、Base URL 和模型可用性。
- 不记录完整请求 Header。

响应结构：

```text
ValidateConfigResult
- provider: DEEPSEEK
- valid: Boolean
- modelAvailable: Boolean
- message: String
- validatedAt: Long
```

错误码：

- `CONFIG_DEEPSEEK_KEY_MISSING`
- `AUTH_DEEPSEEK_KEY_INVALID`
- `CONFIG_BASE_URL_INVALID`
- `MODEL_TEXT_INVALID`
- `NETWORK_FAILED`
- `REQUEST_TIMEOUT`

### 7.7 API-07 验证 OpenAI Image 配置

用途：设置页点击“验证配置”。

请求参数：

```text
ValidateOpenAIImageConfigRequest
- baseUrl: String
- imageModel: String
- apiKeySecureRef: SecureKeyRef
```

调用方式：

- 优先使用轻量请求、Key 有效性验证或模型可访问性验证。
- MVP 不通过生成测试图片验证配置。
- 不默认消耗用户 OpenAI Image API 生图额度。

响应结构：

```text
ValidateConfigResult
- provider: OPENAI_IMAGE
- valid: Boolean
- modelAvailable: Boolean
- message: String
- validatedAt: Long
```

错误码：

- `CONFIG_OPENAI_KEY_MISSING`
- `AUTH_OPENAI_KEY_INVALID`
- `CONFIG_BASE_URL_INVALID`
- `MODEL_IMAGE_INVALID`
- `NETWORK_FAILED`
- `REQUEST_TIMEOUT`

### 7.8 API-08 优化提示词

用途：首页用户输入中文描述后，调用 DeepSeek 输出中英双语结构化提示词。

请求参数：

```text
PromptOptimizeRequest
- requestId: String
- rawInput: String
- styleId: String
- styleName: String
- imageSize: ImageSize?
- imageCount: Int?
- textModel: String
- baseUrl: String
- apiKeySecureRef: SecureKeyRef
- locale: zh-CN
```

说明：

- `rawInput` 为用户输入的中文文本，不包含音频、录音或语音识别参数。
- MVP 不包含图片用途或模板选择入口，不传 `usageTemplateId`。
- 风格、尺寸、数量可作为提示词优化上下文。

响应结构：

```text
PromptOptimizeResponse
- requestId: String
- chinesePrompt: String
- englishPrompt: String
- styleDescription: String
- subject: String
- background: String
- composition: String
- lightingAndColor: String
- extraKeywords: List<String>
- textModel: String
- createdAt: Long
```

错误码：

- `PROMPT_INPUT_EMPTY`
- `CONFIG_DEEPSEEK_KEY_MISSING`
- `AUTH_DEEPSEEK_KEY_INVALID`
- `CONFIG_BASE_URL_INVALID`
- `MODEL_TEXT_INVALID`
- `NETWORK_FAILED`
- `REQUEST_TIMEOUT`
- `PROMPT_RESULT_EMPTY`
- `PROMPT_OPTIMIZE_FAILED`

### 7.9 API-09 生成图片

用途：提示词编辑页点击“生成图片”，或历史记录/预览页点击“重新生成”。

请求参数：

```text
ImageGenerateRequest
- requestId: String
- sourceHistoryId: String?
- finalPrompt: String
- finalPromptLanguage: PromptLanguage
- styleId: String
- styleName: String
- imageSize: ImageSize
- imageCount: Int
- imageModel: String
- baseUrl: String
- apiKeySecureRef: SecureKeyRef
```

响应结构：

```text
ImageGenerateResponse
- requestId: String
- images: List<GeneratedImage>
- imageModel: String
- imageSize: ImageSize
- imageCount: Int
- createdAt: Long
```

```text
GeneratedImage
- imageId: String
- remoteUrl: String?
- base64DataRef: String?
- appCachePath: String?
- galleryUri: String?
- mimeType: String?
- width: Int?
- height: Int?
- savedToGallery: Boolean
```

说明：

- 外部 API 返回远程 URL 时，记录 `remoteUrl`。
- 外部 API 返回 base64 时，不把完整 base64 长期写入历史记录；应先写入应用缓存目录，再记录 `appCachePath`。
- 生成完成后只进入应用内结果态，不自动写入系统相册。
- 用户主动点击保存后，才写入系统相册或用户可见目录。

错误码：

- `FINAL_PROMPT_EMPTY`
- `CONFIG_OPENAI_KEY_MISSING`
- `AUTH_OPENAI_KEY_INVALID`
- `CONFIG_BASE_URL_INVALID`
- `MODEL_IMAGE_INVALID`
- `IMAGE_SIZE_UNSUPPORTED`
- `IMAGE_COUNT_EXCEEDED`
- `NETWORK_FAILED`
- `REQUEST_TIMEOUT`
- `IMAGE_GENERATE_FAILED`

### 7.10 API-10 读取历史列表

请求参数：

```text
ReadHistoryListRequest
- limit: Int
- offset: Int
- sort: DESC_BY_CREATED_AT
```

响应结构：

```text
HistoryListResult
- items: List<GenerationHistorySummary>
- total: Int
- hasMore: Boolean
```

错误码：`HISTORY_READ_FAILED`。

### 7.11 API-11 读取历史详情

请求参数：

```text
ReadHistoryDetailRequest
- historyId: String
```

响应结构：

```text
HistoryDetailResult
- history: GenerationHistory
```

错误码：`HISTORY_NOT_FOUND`、`HISTORY_READ_FAILED`。

### 7.12 API-12 新增历史记录

请求参数：

```text
CreateHistoryRequest
- rawInput: String
- styleId: String
- styleName: String
- imageSize: ImageSize?
- imageCount: Int?
- status: GenerationTaskStatus
- createdAt: Long
```

响应结构：

```text
CreateHistoryResult
- historyId: String
- created: Boolean
```

错误码：`LOCAL_STORAGE_FAILED`。

### 7.13 API-13 更新历史记录

请求参数：

```text
UpdateHistoryRequest
- historyId: String
- status: GenerationTaskStatus
- promptOptimizeResult: PromptOptimizeResult?
- finalPrompt: String?
- finalPromptLanguage: PromptLanguage?
- imageSize: ImageSize?
- imageCount: Int?
- images: List<GeneratedImage>?
- error: AppError?
- updatedAt: Long
```

响应结构：

```text
UpdateHistoryResult
- historyId: String
- updated: Boolean
- status: GenerationTaskStatus
```

错误码：`HISTORY_NOT_FOUND`、`LOCAL_STORAGE_FAILED`。

### 7.14 API-14 删除单条历史记录

请求参数：

```text
DeleteHistoryRequest
- historyId: String
- clearAppCacheIfUnused: Boolean
- confirm: Boolean
```

响应结构：

```text
DeleteHistoryResult
- historyId: String
- deleted: Boolean
- galleryImageDeleted: Boolean
```

说明：

- `galleryImageDeleted` 必须为 `false`。
- 删除历史记录只移除应用内记录。
- 可按缓存策略清理应用内部缓存。
- 不删除用户已保存到系统相册的图片。

错误码：`HISTORY_NOT_FOUND`、`LOCAL_STORAGE_FAILED`。

### 7.15 API-15 清空历史记录

请求参数：

```text
ClearHistoryRequest
- clearAppCacheIfUnused: Boolean
- confirm: Boolean
```

响应结构：

```text
ClearHistoryResult
- cleared: Boolean
- clearedCount: Int
- galleryImagesDeleted: Boolean
```

说明：`galleryImagesDeleted` 必须为 `false`。

错误码：`LOCAL_STORAGE_FAILED`。

### 7.16 API-16 读取风格模板

请求参数：

```text
ReadStyleTemplatesRequest
- enabledOnly: Boolean
```

响应结构：

```text
StyleTemplateListResult
- templates: List<StyleTemplate>
```

错误码：`LOCAL_STORAGE_FAILED`。

### 7.17 API-17 保存图片到系统相册或用户可见目录

请求参数：

```text
SaveImageRequest
- historyId: String
- imageId: String
- sourceRemoteUrl: String?
- sourceAppCachePath: String?
- displayName: String?
- mimeType: String?
```

响应结构：

```text
SaveImageResult
- imageId: String
- saved: Boolean
- galleryUri: String?
- savedAt: Long
```

说明：

- 只有用户主动点击保存才调用。
- 保存成功后更新 `GeneratedImage.savedToGallery` 和 `galleryUri`。
- Android 版本差异由系统能力层处理，优先使用 MediaStore。

错误码：`IMAGE_NOT_AVAILABLE`、`IMAGE_SAVE_FAILED`。

### 7.18 API-18 复制提示词

请求参数：

```text
CopyPromptRequest
- historyId: String?
- promptType: PromptCopyType
- text: String
```

```text
PromptCopyType
- CHINESE_PROMPT
- ENGLISH_PROMPT
- FINAL_PROMPT
```

响应结构：

```text
CopyPromptResult
- copied: Boolean
- promptType: PromptCopyType
- copiedAt: Long
```

错误码：`CLIPBOARD_FAILED`。

### 7.19 API-19 清理应用内部图片缓存

请求参数：

```text
ClearImageCacheRequest
- historyId: String?
- onlyUnused: Boolean
```

响应结构：

```text
ClearImageCacheResult
- cleared: Boolean
- clearedBytes: Long?
```

说明：

- 只清理 App 内部缓存目录。
- 不删除系统相册图片。

错误码：`LOCAL_STORAGE_FAILED`。

## 8. 数据模型设计

### 8.1 ApiProvider

```text
ApiProvider
- DEEPSEEK
- OPENAI_IMAGE
```

### 8.2 SecureKeyRef

```text
SecureKeyRef
- provider: ApiProvider
- alias: String
- exists: Boolean
- updatedAt: Long?
```

说明：

- `SecureKeyRef` 是安全存储引用，不是明文 Key。
- 明文 API Key 只在保存配置和发起对应 API 请求时短暂出现。

### 8.3 ProviderConfig

```text
ProviderConfig
- provider: ApiProvider
- apiKeySecureRef: SecureKeyRef
- apiKeyMasked: String
- baseUrl: String
- modelName: String
- modelDisplayName: String?
- lastValidationStatus: ValidationStatus
- lastValidationMessage: String?
- createdAt: Long
- updatedAt: Long
```

### 8.4 ValidationStatus

```text
ValidationStatus
- UNVALIDATED
- VALIDATING
- VALID
- INVALID
```

### 8.5 DefaultGenerationSettings

```text
DefaultGenerationSettings
- defaultStyleId: String
- defaultImageSize: ImageSize
- defaultImageCount: Int
- defaultPromptLanguage: PromptLanguage
```

默认值建议：

- `defaultPromptLanguage`: `ENGLISH`
- `defaultImageCount`: `1`
- `defaultImageSize`: `1024x1024`

### 8.6 ImageSize

```text
ImageSize
- id: String
- label: String
- width: Int
- height: Int
- providerValue: String
```

建议内置：

| label | providerValue |
| --- | --- |
| 正方形 | 1024x1024 |
| 竖图 | 1024x1536 |
| 横图 | 1536x1024 |

### 8.7 PromptLanguage

```text
PromptLanguage
- CHINESE
- ENGLISH
```

### 8.8 StyleTemplate

```text
StyleTemplate
- id: String
- name: String
- description: String
- promptHints: List<String>
- compositionHints: List<String>
- lightingHints: List<String>
- enabled: Boolean
- sortOrder: Int
```

第一版内置风格：

- 写实摄影
- 电影感
- 二次元动漫
- 国风插画
- 电商产品图
- 人像写真
- 极简海报
- 3D 渲染
- 赛博朋克
- Logo / 图标

### 8.9 PromptOptimizeResult

```text
PromptOptimizeResult
- requestId: String
- chinesePrompt: String
- englishPrompt: String
- styleDescription: String
- subject: String
- background: String
- composition: String
- lightingAndColor: String
- extraKeywords: List<String>
- textModel: String
- createdAt: Long
```

### 8.10 GeneratedImage

```text
GeneratedImage
- imageId: String
- remoteUrl: String?
- appCachePath: String?
- galleryUri: String?
- mimeType: String?
- width: Int?
- height: Int?
- savedToGallery: Boolean
- createdAt: Long
```

### 8.11 GenerationTaskStatus

```text
GenerationTaskStatus
- OPTIMIZING
- OPTIMIZE_FAILED
- WAITING_EDIT
- WAITING_GENERATE
- GENERATING
- GENERATE_FAILED
- GENERATED
```

### 8.12 GenerationHistorySummary

```text
GenerationHistorySummary
- id: String
- rawInput: String
- styleName: String
- finalPrompt: String?
- imageSize: ImageSize?
- imageCount: Int?
- firstImage: GeneratedImage?
- status: GenerationTaskStatus
- errorMessage: String?
- createdAt: Long
- updatedAt: Long
```

### 8.13 GenerationHistory

```text
GenerationHistory
- id: String
- rawInput: String
- styleId: String
- styleName: String
- chinesePrompt: String?
- englishPrompt: String?
- promptOptimizeResult: PromptOptimizeResult?
- finalPrompt: String?
- finalPromptLanguage: PromptLanguage?
- imageSize: ImageSize?
- imageCount: Int?
- imageModel: String?
- textModel: String?
- images: List<GeneratedImage>
- status: GenerationTaskStatus
- errorCode: String?
- errorMessage: String?
- sourceHistoryId: String?
- createdAt: Long
- updatedAt: Long
```

说明：

- 重新生成建议新增一条历史记录。
- 新记录的 `sourceHistoryId` 指向原记录。
- 不覆盖原历史，方便追溯。

### 8.14 PageUiState

```text
PageUiState<T>
- loading: Boolean
- data: T?
- error: AppError?
```

页面可根据业务扩展：

- 首页：历史加载中、优化中、生成中、图片加载。
- 设置页：读取配置中、验证配置中。
- 图片预览页：图片加载中、保存中。

## 9. 本地缓存与持久化策略

| 数据 | 是否持久化 | 建议存储位置 | 说明 |
| --- | --- | --- | --- |
| DeepSeek API Key | 是 | Android Keystore 或安全存储 | 加密保存，不明文展示 |
| OpenAI Image API Key | 是 | Android Keystore 或安全存储 | 加密保存，不明文展示 |
| API Key 掩码 | 是 | DataStore | 设置页展示，如 `sk-****abcd` |
| Base URL | 是 | DataStore | DeepSeek/OpenAI 分别保存 |
| 模型名称 | 是 | DataStore | 文本模型、生图模型 |
| 默认风格 | 是 | DataStore | 编辑页和首页默认参数 |
| 默认尺寸 | 是 | DataStore | 编辑页和设置页使用 |
| 默认数量 | 是 | DataStore | 编辑页和设置页使用 |
| 风格模板 | 是 | 静态资源或内置数据 | 第一版不支持自定义 |
| 历史记录 | 是 | Room 或等价本地数据库 | 关闭 App 后仍可查看 |
| 用户编辑后的提示词 | 是 | 历史记录表 | 用于复制、详情、重新生成 |
| 图片 remoteUrl | 是 | 历史记录表 | 外部 API 返回 URL 时保存 |
| 图片 appCachePath | 是 | 历史记录表 | base64 写入缓存后保存路径 |
| 图片 galleryUri | 是 | 历史记录表 | 用户主动保存后写入 |
| 图片缩略图缓存 | 可缓存 | 图片加载库缓存或应用缓存 | 提升列表滚动性能 |
| 配置验证结果 | 可持久化 | DataStore | 设置页展示最近结果 |
| 当前输入框草稿 | 可选 | 内存或 DataStore | PRD 未强制 |

不应持久化：

- 完整明文 API Key。
- 完整 Authorization Header。
- 包含 API Key 的请求日志。
- 大体积 base64 图片正文。
- 用户已保存到相册的图片删除权限状态。

## 10. 页面依赖接口

### 10.1 生图首页

依赖接口：

- API-01 读取本地配置。
- API-08 优化提示词。
- API-09 生成图片。
- API-10 读取历史列表。
- API-12 新增历史记录。
- API-13 更新历史记录。
- API-14 删除单条历史记录。
- API-16 读取风格模板。
- API-17 保存图片到系统相册或用户可见目录。
- API-18 复制提示词。

页面数据：

- 顶部模型或平台名称。
- 默认尺寸和默认数量。
- 历史任务列表。
- 当前输入文本。
- 优化中/生成中状态。

### 10.2 提示词编辑页

依赖接口：

- API-01 读取本地配置。
- API-09 生成图片。
- API-11 读取历史详情。
- API-13 更新历史记录。
- API-16 读取风格模板。

页面数据：

- 中文书面提示词。
- 英文生图提示词。
- 最终提示词语言。
- 风格、尺寸、数量。
- OpenAI Image 配置状态。

### 10.3 设置页

依赖接口：

- API-01 读取本地配置。
- API-02 保存 DeepSeek 配置。
- API-03 保存 OpenAI Image 配置。
- API-04 删除 DeepSeek 配置。
- API-05 删除 OpenAI Image 配置。
- API-06 验证 DeepSeek 配置。
- API-07 验证 OpenAI Image 配置。
- API-15 清空历史记录。
- API-16 读取风格模板。

页面数据：

- API Key 掩码。
- Base URL。
- 文本模型。
- 生图模型。
- 默认风格、尺寸、数量。
- 配置验证状态。
- 数据管理状态。

### 10.4 图片预览页

依赖接口：

- API-09 生成图片。
- API-11 读取历史详情。
- API-13 更新历史记录。
- API-14 删除单条历史记录。
- API-17 保存图片到系统相册或用户可见目录。
- API-18 复制提示词。

页面数据：

- 当前图片。
- 多图序号。
- 最终提示词。
- 保存状态。
- 删除状态。

### 10.5 历史记录详情页

依赖接口：

- API-09 生成图片。
- API-11 读取历史详情。
- API-14 删除单条历史记录。
- API-18 复制提示词。

页面数据：

- 用户原始输入。
- 风格。
- 中文书面提示词。
- 英文生图提示词。
- 最终使用的提示词。
- 图片尺寸、数量、生成时间。
- 生成结果图片。

### 10.6 确认弹窗

依赖接口：

- API-04 删除 DeepSeek 配置。
- API-05 删除 OpenAI Image 配置。
- API-14 删除单条历史记录。
- API-15 清空历史记录。

### 10.7 轻提示

依赖接口：

- 所有成功/失败操作返回的 `AppError.message` 或成功文案。

## 11. 主流程数据流

### 11.1 启动流程

```text
App 启动
 -> API-01 读取本地配置
 -> API-10 读取历史列表
 -> 生图首页展示顶部模型/平台名称和历史记录
```

### 11.2 提示词优化流程

```text
用户输入中文文本
 -> 校验输入非空
 -> 校验 DeepSeek 配置存在
 -> API-12 创建历史记录，状态 OPTIMIZING
 -> API-08 调用 DeepSeek 优化提示词
 -> 成功：API-13 更新历史，状态 WAITING_EDIT
 -> 失败：API-13 更新历史，状态 OPTIMIZE_FAILED，保存错误码
```

### 11.3 提示词编辑与生成流程

```text
用户进入提示词编辑页
 -> 编辑中文/英文提示词
 -> 选择最终提示词语言，默认英文
 -> 选择风格、尺寸、数量
 -> 校验最终提示词非空
 -> 校验 OpenAI Image 配置存在
 -> API-13 更新历史，状态 GENERATING
 -> API-09 调用 OpenAI Image API
 -> 成功：保存图片 remoteUrl 或 appCachePath，状态 GENERATED
 -> 失败：状态 GENERATE_FAILED，保存错误码
```

### 11.4 图片保存流程

```text
用户点击保存
 -> 检查图片 remoteUrl 或 appCachePath 是否可用
 -> API-17 写入系统相册或用户可见目录
 -> API-13 更新 GeneratedImage.galleryUri 和 savedToGallery
```

### 11.5 重新生成流程

```text
用户点击重新生成
 -> 读取原历史记录 finalPrompt、style、imageSize、imageCount
 -> 创建新历史记录，sourceHistoryId 指向原记录
 -> 调用 API-09 生成图片
 -> 保存新记录结果
```

### 11.6 删除历史流程

```text
用户点击删除
 -> 确认弹窗
 -> API-14 删除应用内历史记录
 -> 可按策略清理应用内部缓存
 -> 不删除用户已保存到系统相册的图片
```

## 12. 登录态、权限、Token、用户信息流转

### 12.1 登录态

第一版不包含账号系统，因此：

- 不设计注册接口。
- 不设计登录接口。
- 不设计退出登录接口。
- 不存在 App 自有用户 ID。
- 不存在 App 自有 Access Token。
- 不存在 App 自有 Refresh Token。
- 不存在云端用户信息。
- 不存在云同步权限校验。

App 启动后直接进入生图首页。API Key 未配置时，不阻断进入首页；用户发起优化或生成时提示进入设置页配置。

### 12.2 外部 API Key 流转

```text
用户在设置页输入 API Key
 -> Android 端保存到安全存储
 -> 设置页只展示掩码
 -> 调用 DeepSeek 时读取 DeepSeek Key
 -> 调用 OpenAI Image API 时读取 OpenAI Key
 -> Key 只进入对应外部 API 请求 Header
 -> 请求结束后不写入日志、不写入历史、不展示明文
 -> 用户删除配置时清除对应 Key
```

### 12.3 权限流转

| 权限/能力 | 使用场景 | 是否必需 | 说明 |
| --- | --- | --- | --- |
| 网络访问 | DeepSeek/OpenAI API 请求 | 是 | 访问用户配置的外部服务 |
| 系统相册/MediaStore 写入 | 用户主动保存图片 | 是 | 仅保存用户主动选择的图片 |
| 剪贴板 | 复制提示词 | 是 | 复制中文、英文或最终提示词 |
| 麦克风 | 无 | 否 | MVP 不包含语音输入 |
| 账号权限 | 无 | 否 | MVP 不包含账号系统 |

## 13. Repository/UseCase 建议

| 模块 | 职责 |
| --- | --- |
| ConfigRepository | 配置读写、默认参数、配置快照 |
| SecureKeyRepository | API Key 加密保存、读取、删除、掩码生成 |
| PromptRepository | DeepSeek 验证配置、提示词优化 |
| ImageGenerationRepository | OpenAI Image 验证配置、图片生成 |
| HistoryRepository | 历史记录增删改查、状态更新 |
| StyleTemplateRepository | 内置风格模板读取 |
| ImageStorageRepository | base64 写缓存、保存到相册、路径管理 |
| ClipboardService | 复制提示词 |
| ErrorMapper | 外部错误、本地错误、系统错误转中文错误码 |

## 14. 安全与日志规范

必须遵守：

- 不内置任何 API Key。
- API Key 仅由用户配置。
- API Key 必须加密保存。
- 设置页只展示掩码。
- 删除配置时清除本地 API Key。
- 日志中禁止输出完整 API Key。
- 日志中禁止输出完整 Authorization Header。
- 不向非用户配置的平台上传 API Key。
- 用户输入内容仅发送给用户配置的 DeepSeek API。
- 最终提示词仅发送给用户配置的 OpenAI Image API。
- 不采集用户生成内容。
- 不上传聊天记录到非用户配置服务。

## 15. Android 开发交付检查清单

- 首页发送后先进入提示词优化，不直接生图。
- 提示词优化接口只接收文本，不包含语音参数。
- MVP 不包含图片用途或模板选择入口。
- DeepSeek 和 OpenAI Image 均支持配置验证。
- OpenAI Image 配置验证不默认生成测试图片。
- API Key 不明文保存、不完整展示、不进入日志。
- 历史记录关闭 App 后仍可查看。
- 重新生成新增历史记录，不覆盖原记录。
- 生成图片不自动写入系统相册。
- 用户点击保存后才写入系统相册或用户可见目录。
- 删除历史记录不删除用户已保存到相册的图片。
- 错误提示必须使用中文。
- 顶部模型栏优先展示当前生图模型可读名称，未配置时回退展示服务平台名称。
