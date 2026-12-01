ALTER TABLE `user`
    ADD COLUMN `leader` BIGINT NULL COMMENT '直属上级用户 ID' AFTER `dept_id`,
    ADD INDEX `idx_user_org_id` (`org_id`);

ALTER TABLE `dept`
    ADD COLUMN `leader` BIGINT NULL COMMENT '部门负责人用户 ID' AFTER `parent_id`;
