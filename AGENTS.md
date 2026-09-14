# AGENTS.md

本文档适用于仓库根目录及其所有子目录，用于指导在本项目中工作的编码代理。若某个子目录存在更具体的 `AGENTS.md`，以离目标文件最近的规则为准。

## 项目概况

- 本项目是 Plasticene 后台管理系统的 Java 后端系统设置服务。
- 主要负责认证登录、用户、部门、角色、菜单以及用户角色、角色菜单关系管理。
- 技术栈为 Java 21、Spring Boot、MyBatis-Plus、MySQL、Redis、JUnit 5 和 Mockito。
- Maven 坐标为 `com.plasticene:plasticene-admin`，父 POM 为 `com.plasticene.boot:plasticene-boot-starter-parent:2025.3.0`。
- 服务默认端口为 `9000`，上下文路径为 `/api`。

## 全栈协作边界

- `plasticene-admin-vben` 是 Vue 前端。
- `plasticene-boot-starter-flow` 是 Java 后端审批流 FLOW 服务。
- `plasticene-admin` 是本系统设置服务。
- 涉及业务功能时，必须检查前端调用、接口 VO、数据库结构和其他后端服务的影响。
- 修改其他仓库前，先读取该仓库根目录的 `AGENTS.md`。
- 后端接口 VO 是接口契约来源；字段变化时同步检查前端类型、表单、列表、详情和回显。
- 一个功能应在同一任务内完成接口、前端接入和联调，不交付只有一端可用的半成品。
- 登录用户信息通过 Redis 在服务间共享。修改 `LoginUser` 的构造、缓存字段或鉴权行为时，必须检查 FLOW 服务等消费方。

## 目录与职责

- `src/main/java/com/plasticene/admin/controller/`：HTTP 接口，统一返回 `ResponseVO`，分页接口返回 `PageResult`。
- `src/main/java/com/plasticene/admin/service/`：业务服务接口。
- `src/main/java/com/plasticene/admin/service/impl/`：业务实现与事务边界。
- `src/main/java/com/plasticene/admin/dao/`：MyBatis Mapper 接口。
- `src/main/java/com/plasticene/admin/entity/`：数据库实体。
- `src/main/java/com/plasticene/admin/model/param/`：写接口参数。
- `src/main/java/com/plasticene/admin/model/query/`：查询参数。
- `src/main/java/com/plasticene/admin/model/dto/`：内部数据传输对象。
- `src/main/java/com/plasticene/admin/model/vo/`：对外接口契约。
- `src/main/java/com/plasticene/admin/filter/`：认证过滤器及注册配置。
- `src/main/resources/mapper/`：MyBatis XML 映射。
- `src/main/resources/application*.yml`：应用与环境配置。
- `project-file/SQL/ptc_admin.sql`：系统设置服务数据库结构参考。
- `src/test/java/`：单元测试、上下文测试与代码生成测试。

## 编码约定

- 使用 Java 21，保持现有 Spring Boot、MyBatis-Plus 和 Plasticene Starter 的实现方式。
- 使用 4 空格缩进、UTF-8、LF 和文件末尾换行；不要为单一需求批量格式化无关文件。
- 可以沿用项目已有的 Lombok、`@Resource`、`PtcBeanUtils` 和 `PtcLambdaQueryWrapper` 用法。
- 新增 Java 文件时，顶级类、接口、枚举或记录必须添加职责说明、作者和创建日期 Javadoc；作者固定为 `ZFJ`，`@since` 使用当天日期，格式为 `yyyy-MM-dd`。
- Controller 只负责参数接收、校验和响应包装，业务逻辑放在 Service。
- 写操作应根据一致性要求使用 `@Transactional(rollbackFor = Exception.class)`，不要在事务提交前产生不可回滚的外部副作用。
- 使用明确的 Param、Query、DTO 和 VO，不直接把 Entity 作为对外接口契约。
- API 路径、响应结构和错误码优先保持向后兼容；需要破坏性调整时，必须同步修改调用方。
- 不记录密码、访问令牌、Cookie、完整登录上下文或其他敏感信息。

## 数据与 MyBatis 约定

- 修改 DAO 方法时，同步检查同名 `src/main/resources/mapper/*Mapper.xml` 的 namespace、statement id、参数和结果类型。
- 修改实体字段时，同步检查表字段、SQL 脚本、Mapper XML、Param、DTO、VO 和前端类型。
- 列表与详情查询应考虑 `orgId` 租户隔离，禁止让普通用户读取或修改其他组织的数据。
- 批量查询关联数据，避免在循环中逐条查询用户、角色、部门或菜单。
- 树形部门和菜单变更必须检查父子关系、排序、删除约束及树结构回显。
- 用户角色和角色菜单关系变更必须检查重复数据、批量替换语义以及登录权限缓存刷新策略。

## 认证与权限约定

- `AuthFilter` 从 `accessToken` 请求头、参数或 Cookie 读取令牌，并从 Redis 恢复 `LoginUser`。
- 修改登录逻辑时，同时检查登录响应、Redis 缓存内容、过期与续期逻辑、退出登录和前端鉴权。
- 用户 ID、组织 ID、部门 ID、角色 ID 等下游鉴权所需字段必须在登录时完整写入 `LoginUser`。
- 修改角色或组织归属后，要明确现有令牌何时生效；不能静默假设缓存中的登录信息会自动更新。
- 新增免认证接口必须通过 `auth.skip-urls` 明确配置，并评估是否会暴露敏感数据。
- 不将生产密钥、真实密码或个人环境地址提交到仓库；新增配置时提供安全默认值或外部注入方式。

## 测试与验证

常用命令：

```bash
mvn test
mvn -Dtest=AuthServiceImplTest test
mvn package -DskipTests
mvn spring-boot:run
```

- 修改 Service、鉴权、数据转换或 Mapper 时，应补充相应的 JUnit 5 测试；纯业务单元测试优先使用 Mockito，避免无必要地启动完整 Spring 上下文。
- `PlasticeneAdminApplicationTests` 和 `CodeGeneratorTest` 会启动 Spring 上下文，可能依赖本地 MySQL、Redis 及父 Starter 构件。
- `CodeGeneratorTest` 具有生成源码的副作用。运行后必须检查 `git status`，确认没有产生意外文件或覆盖现有代码。
- 交付前至少运行与改动直接相关的测试和 `mvn package -DskipTests`；涉及数据库查询时，还应在可用环境中验证 Mapper SQL。
- 若外部服务不可用导致测试无法执行，必须准确说明未运行或失败的项目，不得声称全部通过。

## 修改与 Git 原则

- 修改前执行 `git status --short`，保留用户已有的未提交修改，不重置、不覆盖、不顺手清理无关文件。
- 新增文件后必须执行 `git add <新增文件路径>`，将新增文件加入暂存区；只暂存当前任务创建的文件。
- 每次交付前分别检查 `git diff`、`git diff --cached`、`git diff --check` 和 `git diff --cached --check`。
- 不自动提交、推送、创建分支或改写 Git 历史，除非用户明确要求。
- 不提交 `.idea/`、`*.iml`、`.DS_Store`、`logs/`、`target/`、`.flattened-pom.xml` 等 IDE、日志、缓存或构建产物。
- Maven 的 flatten 插件可能生成 `.flattened-pom.xml`；测试或构建后应确认它没有被误加入变更。
- 数据库迁移、批量删除、权限重置和缓存清理属于高影响操作，执行前必须确认目标和影响范围。

## 交付说明

完成任务时应简洁说明：修改内容、关键文件、接口或数据契约变化、执行过的测试、未验证项及外部依赖。若工作区原本存在无关修改，应说明已保留且未纳入本次变更。
