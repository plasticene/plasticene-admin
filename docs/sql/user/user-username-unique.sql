-- 用户名全局唯一约束，与当前仅按用户名登录的接口保持一致。
-- 在目标数据库中人工核对执行；不自动合并或删除重复账号。
-- 1. 先检查重复用户名（按 username 列现有排序规则比较，包括大小写等价情况）。
SELECT username, COUNT(*) AS duplicate_count
FROM `user`
GROUP BY username
HAVING COUNT(*) > 1;

-- 2. 上述查询无结果后执行；如有重复，先由业务方确认处理方式。
-- 若执行期间出现新的重复用户名，唯一索引创建会失败，不会清理已有数据。
-- 已存在同名索引时无需重复执行。
ALTER TABLE `user`
    ADD UNIQUE KEY `uk_user_username` (`username`) COMMENT '用户名全局唯一';
