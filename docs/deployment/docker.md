# Docker 生产运行

生产通过 `application-prod.yml` 启动 Java 21 可执行 JAR，端口 9000、上下文 `/api`，由 Nginx 代理，不映射公网端口。

必须提供 `SPRING_PROFILES_ACTIVE=prod`、`SPRING_DATASOURCE_URL`、`SPRING_DATASOURCE_USERNAME`、`SPRING_DATASOURCE_PASSWORD`、`SPRING_DATA_REDIS_HOST`、`SPRING_DATA_REDIS_PASSWORD`。生产数据源连接池最大 8，最小空闲 2。

FLOW HTTP、业务字段、事件投递和超时调度全部启用，保持默认事件与超时扫描参数。`application-prod.yml` 默认关闭 API 日志，Docker 后端容器通过 `PTC_API_LOG_ENABLE=true` 开启请求参数和响应日志，写入 `app-interface.log`。认证 Controller 使用 `@ApiLogIgnore`，不记录登录密码或令牌。

首次部署向独立的新 MySQL 8 `ptc_admin` 库导入已维护的 `project-file/SQL/ptc_admin.sql`，不再叠加执行 `docs/sql/` 中的历史基线。日常发布不自动执行 SQL。

统一发布入口与详细操作见相邻前端仓库 `docs/deployment/docker.md`。数据库密码由服务器生成保存，应用使用独立的 `ptc` 数据库账号。应用回退不回退数据库。

生产日志由 `logback-spring.xml` 加载 `prod` 环境，输出控制台与 INFO/WARN/ERROR 文件；目录 `/app/logs/plasticene-admin/` 挂载到宿主机 `/opt/plasticene/logs/plasticene-admin/`。按日期及大小滚动，保留 15 天，各类归档上限 300MB。生产关闭 SQL DEBUG，文件无 ANSI 颜色控制符。

前端宿主机端口 8080；MySQL 映射 23306、Redis 映射 26379，容器内部访问仍使用 mysql:3306、redis:6379。
