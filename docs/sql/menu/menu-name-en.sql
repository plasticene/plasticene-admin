-- 在目标库执行，为系统内置目录、菜单和按钮补齐英文名称。
-- 字段已存在时只补齐 NULL。已维护或主动清空的英文名保留原值。
SET @menu_name_en_ddl = IF(
    EXISTS (
        SELECT 1
        FROM information_schema.columns
        WHERE table_schema = DATABASE()
          AND table_name = 'menu'
          AND column_name = 'name_en'
    ),
    'SELECT 1',
    'ALTER TABLE menu ADD COLUMN name_en varchar(100) DEFAULT NULL COMMENT ''菜单英文名称'' AFTER name'
);
PREPARE menu_name_en_stmt FROM @menu_name_en_ddl;
EXECUTE menu_name_en_stmt;
DEALLOCATE PREPARE menu_name_en_stmt;

UPDATE menu AS m
JOIN (
    SELECT 1 AS id, '概览' AS name, 'Dashboard' AS name_en
    UNION ALL SELECT 2, '分析页', 'Analytics'
    UNION ALL SELECT 3, '工作台', 'Workspace'
    UNION ALL SELECT 4, '演示', 'Demos'
    UNION ALL SELECT 5, 'Ant Design  Vue', 'Ant Design Vue'
    UNION ALL SELECT 6, '系统设置', 'System Settings'
    UNION ALL SELECT 7, '菜单管理', 'Menu Management'
    UNION ALL SELECT 8, '角色管理', 'Role Management'
    UNION ALL SELECT 9, '部门管理', 'Department Management'
    UNION ALL SELECT 13, '查看', 'View'
    UNION ALL SELECT 14, '用户管理', 'User Management'
    UNION ALL SELECT 16, '审批流管理', 'Workflow Management'
    UNION ALL SELECT 17, '流程管理', 'Process Management'
    UNION ALL SELECT 18, '流程分类', 'Workflow Categories'
    UNION ALL SELECT 19, '流程模型', 'Workflow Models'
    UNION ALL SELECT 20, '流程表单', 'Workflow Forms'
    UNION ALL SELECT 21, '动态表单生成示例', 'Dynamic Form Demo'
    UNION ALL SELECT 22, '审批中心', 'Approval Center'
    UNION ALL SELECT 23, '发起审批', 'Start Approval'
    UNION ALL SELECT 24, '我的申请', 'My Requests'
    UNION ALL SELECT 25, '我的待办', 'My Pending Tasks'
    UNION ALL SELECT 26, '我的已办', 'My Completed Tasks'
    UNION ALL SELECT 27, '抄送我的', 'Copied to Me'
    UNION ALL SELECT 28, '流程状态图标', 'Workflow Status Icons'
    UNION ALL SELECT 29, '审批概览', 'Approval Overview'
    UNION ALL SELECT 30, '流程实例', 'Workflow Instances'
    UNION ALL SELECT 31, '数据总览', 'Approval Dashboard'
    UNION ALL SELECT 32, '业务审批示例', 'Business Approval Demo'
) AS seed ON seed.id = m.id AND seed.name = m.name
SET m.name_en = seed.name_en
WHERE m.name_en IS NULL;
