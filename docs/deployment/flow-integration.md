# 统一后台的 FLOW 接入与部署

`plasticene-admin` 是系统设置、流程管理和采购审批的统一宿主。服务端口为 9000，上下文为 `/api`，前端开发代理统一转发到该应用。部署本系统无需启动 `plasticene-boot-flow-example`；该模块保留独立 Starter 演示和请假命令行示例。

## 代码归属

- `com.plasticene.admin.system.auth`：登录、认证过滤器、令牌配置及登录接口模型。
- `com.plasticene.admin.system.user`：用户和用户角色关系。
- `com.plasticene.admin.system.dept`：部门。
- `com.plasticene.admin.system.role`：角色和角色菜单关系。
- `com.plasticene.admin.system.menu`：菜单。
- `com.plasticene.admin.flow.provider`：按组织查询本地用户、部门和角色。
- `com.plasticene.admin.flow.config`：基于登录身份的流程授权策略。
- `com.plasticene.admin.flow.demo.purchase`：采购审批示例，按 `controller`、`service`、`dao`、`entity`、`model.param`、`model.vo`、`config`、`listener` 分类。

采购 Mapper 继承项目 `BaseMapperX`，普通查询、状态更新和分页使用 MyBatis-Plus；幂等插入保留 MySQL 自定义 SQL，行锁查询保留 `FOR UPDATE`，采购用途 JSON 使用 `JacksonTypeHandler` 映射。

业务包内部按需放置 Controller、Service、DAO、Entity 和接口模型。新增功能放在其所属业务包；不恢复根目录下统一的 controller/service/entity 分层。代码生成入口 `CodeGeneratorTest` 显式指定功能包，使用前按目标表调整 basePackage 和 tables；该测试会生成代码，不纳入日常单元测试。

FLOW 引擎、自动装配、REST 和业务字段能力仍由基础库提供。admin 显式依赖 `plasticene-boot-starter-flow`、`plasticene-flow-rest` 和 `plasticene-flow-business-fields`，不复制引擎实现。系统设置接口路径和响应结构不变，流程接口统一为 `/api/flow/**`。

## 数据库准备

FLOW、采购业务和系统设置共用 admin 的数据源和 Spring 事务管理器。以下脚本只供发布人员核对后手动执行，应用不自动建表或导入数据。

目标 admin 库尚无 FLOW 表时，依次执行：

1. [FLOW 基线](../sql/flow/flow-schema.sql)：引擎的模型、定义、实例、任务、事件等表。
2. [审批列表字段](../sql/flow/flow-approval-list-fields.sql)：分类字段配置及实例检索值。
3. [采购申请](../sql/purchase/purchase-apply.sql)：采购业务表。

FLOW 脚本快照来自基础库 `plasticene-flow/docs/sql/mysql/baseline/flow-schema.sql` 及 `docs/sql/flow-approval-list-fields.sql`。后续升级须按对应版本的迁移说明更新，不能在已有 FLOW 表上重新执行基线。MySQL 要求 8.x。

如需保留旧 FLOW 库的数据：

1. 停止旧 FLOW 服务及所有写入，备份旧库和目标 admin 库；迁移期间保持新 admin 停止，避免双端消费事件。
2. 对照当前基线核查旧库结构；若缺少 `form_mode`、`var_info`，按基础库 `plasticene-flow/docs/sql/mysql/README.md` 完成结构升级和变量快照转换。迁移工具使用 admin 模块的运行类路径及 MySQL 驱动，数据库凭据通过专用环境变量注入。
3. 将全部 `flow_*` 表和 `purchase_apply` 的结构、数据迁入 admin 库，包括事件 outbox、超时记录及业务字段检索表；完整保留主键、关联 ID 和自增值。不要只复制模型和任务，也不要覆盖目标库已有同名表。
4. 核对逐表行数、采购单与实例 ID、组织/用户/部门/角色 ID 的对应关系。发生主键或身份冲突时先制定映射方案，不能直接合并。
5. 核查未完成实例、待投递/失败事件及超时记录，再启动 admin。仅保留一个事件消费宿主；必要时通过既有事件管理接口处理失败事件。

## 配置与发布

数据库、Redis 及密码通过部署环境提供，不沿用示例服务连接配置。可使用 `SPRING_DATASOURCE_URL`、`SPRING_DATASOURCE_USERNAME`、`SPRING_DATASOURCE_PASSWORD`、`SPRING_DATA_REDIS_HOST`、`SPRING_DATA_REDIS_PASSWORD` 覆盖对应 Spring 配置，并按发布环境设置 `SPRING_PROFILES_ACTIVE`。

admin 默认开启 `ptc.flow.http.enabled`、`ptc.flow.business-fields.enabled` 和 `ptc.flow.event.enabled`。事件投递负责把采购审批终态回写到业务表，不能在需要该闭环时关闭。超时调度默认关闭，与此前普通示例服务一致；启用前核查节点规则及超时处理配置。审批业务字段开启后会在启动时检查扩展表，须先完成数据库准备。

请求沿用 admin 的认证过滤器，采购服务从可信登录上下文获取用户和组织。`flow.provider.FlowOrganizationProviderImpl` 通过本地系统设置服务按 orgId 查询组织数据，无需 HTTP 请求上下文。`flow.config.FlowAuthorizationConfiguration` 允许普通账号在本组织内查看审批概览并体验流程功能，模型、表单和分类的删除只允许管理员。引擎继续按业务入口检查实例可见性和任务办理权限。

前端开发只启动 admin 和 `pnpm dev:antd`。生产反向代理将 `/api/**` 转发到 admin，保留 `/api` 上下文路径，无需再配置 8886 流程服务。

## 采购审批验收

配置 `PTC_ADMIN_PURCHASE_APPROVAL_ORG_ID` 为本公司的实际组织 ID，配置 `PTC_ADMIN_PURCHASE_APPROVAL_MANAGER_USER_IDS` 为有效的本组织流程管理员 ID，多个 ID 用英文逗号分隔。流程编码默认 `purchase-approval`，可通过 `PTC_ADMIN_PURCHASE_APPROVAL_PROCESS_CODE` 指定。配置由 admin 启动时读取。

数据库结构准备完成后，admin 自动补齐 `purchase` 分类和采购审批草稿，或沿用匹配的已有业务审批模型及发布版本。流程管理员在管理台配置真实审批人、发起范围和分支，再发布草稿。采购变量契约由 `PurchaseFlowConfiguration` 提供。`amount` 为数字，`category` 为字符串，`urgent` 为数字 0/1。

启动时发现编码冲突会记录组织、编码和冲突模型，admin 照常启动。受影响的新采购提交会提示配置冲突，已有待办继续办理。保留旧模型，由采购方将编码改为未占用值，随下一次正常发布补齐新草稿。可选用 SQL 为未占用的编码预置草稿，编码、分类、表单模式和管理员须与部署要求一致。

进入前端“演示 → 业务审批示例”，提交采购单，再由审批人完成待办。采购接口仍使用 `/api/flow/demo/purchase/**`，同一次提交重试保持 requestNo 不变。验证审批通过、拒绝、取消均能回写采购状态；事件异步处理允许短暂延迟。审批通过后的行政通知仍仅为事务提交后输出的模拟日志。

单元测试与打包：

```bash
mvn -Dtest=AuthServiceImplTest,FlowAuthorizationConfigurationTest,FlowOrganizationProviderImplTest,PurchaseApplyServiceTest,PurchaseFlowEventConsumerTest,PurchaseFlowConfigurationTest,PurchaseApplyMapperTest,SystemMapperConfigurationTest test
mvn package -DskipTests
java -jar target/plasticene-admin-0.0.1-SNAPSHOT.jar
```

构建使用与父 POM 一致的 Spring Boot 插件版本执行 repackage，生成包含运行依赖的可执行 JAR。

真实 MySQL 的锁、事务回滚、Mapper SQL、登录与完整事件投递须在准备完成的环境中联调；这些操作不由纯单元测试替代。
