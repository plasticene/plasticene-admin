-- 创建数据库，字符集为 utf8mb4，排序规则为 utf8mb4_general_ci
CREATE DATABASE ptc_admin
    DEFAULT CHARACTER SET utf8mb4
    COLLATE utf8mb4_general_ci;

-- 选择使用该数据库
USE ptc_admin;

-- ----------------------------
-- Table structure for user
-- ----------------------------
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user` (
                        `id` bigint(20) NOT NULL COMMENT '主键',
                        `org_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '公司id',
                        `user_name` varchar(32) NOT NULL COMMENT '用户名',
                        `password` varchar(100) NOT NULL COMMENT '密码',
                        `nickname` varchar(32) NOT NULL COMMENT '昵称',
                        `mobile` varchar(20) NOT NULL COMMENT '手机号',
                        `email` varchar(50) DEFAULT NULL COMMENT '邮箱',
                        `gender` tinyint(4) NOT NULL DEFAULT '0' COMMENT '性别 0：男  1：女',
                        `status` tinyint(4) NOT NULL DEFAULT '0' COMMENT '状态  0：正常  -1：停用',
                        `creator` bigint(20) NOT NULL COMMENT '创建人',
                        `updater` bigint(20) DEFAULT NULL COMMENT '更新人',
                        `create_time` datetime DEFAULT NULL COMMENT '创建时间',
                        `update_time` datetime DEFAULT NULL COMMENT '更新时间',
                        PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';