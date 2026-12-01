# API 多语言

接口根据 `Accept-Language` 返回简体中文或英文文案。支持 `zh-CN`、`en-US` 及语言简写 `zh`、`en`。服务按请求提供的语言优先级选择支持的语言，缺省和不支持的语言使用简体中文。

响应结构为原有的 `code`、`msg` 和 `data`。调用方应通过 `code` 判断结果。参数校验响应的字段错误仍保存在 `data` 中。接口业务数据中的菜单名称、字典标签和流程名称由业务配置提供。

新增业务异常时使用 `BizException.localized`，传入消息键、中文兜底文案及格式化参数。在所属模块的中文和英文资源中加入对应键。Web Starter 的通用文案位于 `i18n/plasticene-web*.properties`，系统管理位于 `i18n/plasticene-admin*.properties`，FLOW 业务文案位于 `i18n/plasticene-flow*.properties`。FLOW 校验消息位于 FLOW Core 的 `ContributorValidationMessages*.properties`，供独立引入 FLOW 的应用使用。

如果宿主应用自定义 Spring `MessageSource`，应将上述三个 `i18n/` 路径中的资源基名加入该消息源，并使用 UTF-8 和中文回退。自定义 `LocaleResolver` 时，MVC 和鉴权过滤器共用该解析器。

可使用 `mvn -Dtest=ApiLocalizationTest test` 验证登录、鉴权和 FLOW 参数校验的中英文响应。该测试使用 MockMvc，无需 MySQL 或 Redis 实例。
