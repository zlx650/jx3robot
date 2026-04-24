CREATE TABLE `t_command`
(
    `id`            int PRIMARY KEY AUTO_INCREMENT COMMENT '指令id',
    `cmd_name`      varchar(128) COMMENT '指令名称',
    `trigger`       varchar(128) COMMENT '触发符',
    `param_count`   int COMMENT '参数数量',
    `cmd_perm`       int COMMENT '权限要求',
    `bind_component` varchar(255) COMMENT '绑定组件',
    `examples`      text COMMENT '示例',
    `cmd_state`  int COMMENT '指令状态：0-创建、1-启用、2-禁用、9-删除',
    `create_time`   bigint COMMENT '创建时间',
    `modify_time`   bigint COMMENT '修改时间',
    `delete_time`   bigint COMMENT '删除时间',
    `remark`        varchar(255) COMMENT '备注',
    `delete_remark` varchar(255) COMMENT '删除备注'
);

CREATE TABLE `t_group`
(
    `id`               int PRIMARY KEY AUTO_INCREMENT COMMENT '群id',
    `out_group_id`     varchar(16) NOT NULL COMMENT '群号',
    `group_type`       int COMMENT '群类别：1-qq群',
    `group_state`      int COMMENT '群状态：0-创建、1-启用、2-禁用、7-封禁、9-删除',
    `valid_begin_time` bigint COMMENT '有效期开始时间',
    `valid_end_time`   bigint COMMENT '有效期结束时间',
    `create_time`      bigint COMMENT '创建时间',
    `modify_time`      bigint COMMENT '修改时间',
    `delete_time`      bigint COMMENT '删除时间',
    `remark`           varchar(255) COMMENT '备注',
    `delete_remark`    varchar(255) COMMENT '删除备注'
);

CREATE TABLE `t_user`
(
    `id`            int PRIMARY KEY AUTO_INCREMENT COMMENT 'id',
    `out_user_id`   varchar(32) NOT NULL COMMENT '用户id',
    `user_type`     int COMMENT '用户类别：1-qq用户',
    `group_id`      bigint         NOT NULL COMMENT '群id',
    `contact_info`  varchar(255) COMMENT '联系方式',
    `user_state`    int COMMENT '群状态：0-创建、1-启用、2-禁用、7-封禁、9-删除',
    `tagList`       int COMMENT '角色标签多选，存储二进制和：1-新手练习、2-猛猛上分、4-娱乐不压力、8-我爱打55、16-随时来找我、32-牛马只能晚上和周末竞技',
    `create_time`   bigint COMMENT '创建时间',
    `modify_time`   bigint COMMENT '修改时间',
    `delete_time`   bigint COMMENT '删除时间',
    `remark`        varchar(255) COMMENT '备注',
    `delete_remark` varchar(255) COMMENT '删除备注'
);

CREATE TABLE `t_game_character`
(
    `id`            int PRIMARY KEY AUTO_INCREMENT COMMENT '绑定id',
    `bind_rank`     int COMMENT '同一个用户绑定列表排名',
    `uid`           varchar(32) COMMENT '游戏角色uid',
    `gc_name`       varchar(32) COMMENT '角色名称',
    `gc_kungfu`     varchar(32) COMMENT '角色门派',
    `score`         int COMMENT '装分',
    `jjc_rank`      int COMMENT 'JJC分数',
    `group_id`      bigint COMMENT '群id',
    `user_id`       bigint COMMENT '用户id',
    `server_code`   varchar(32) COMMENT '服务器名称',
    `gc_state`      int COMMENT '角色状态：0-创建、1-启用、2-禁用、8-通用、9-删除',
    `default_gc`    int COMMENT '默认角色：0-否 1-是',
    `create_time`   bigint COMMENT '创建时间',
    `modify_time`   bigint COMMENT '修改时间',
    `delete_time`   bigint COMMENT '删除时间',
    `remark`        varchar(255) COMMENT '备注',
    `delete_remark` varchar(255) COMMENT '删除备注'
);

CREATE TABLE `t_application`
(
    `id`                int PRIMARY KEY AUTO_INCREMENT COMMENT '求职id',
    `application_mode`    varchar(32) COMMENT '求职模式：22，33，55',
    `application_desc`  varchar(255) COMMENT '求职描述',
    `group_id`          bigint COMMENT '群id',
    `gc_id`             int COMMENT 'game_character_id',
    `server_code`       varchar(32) COMMENT '服务器id',
    `application_state` int COMMENT '求职状态：0-创建、1-求职中、3-取消、4-关闭、9-删除',
    `expire_time`       bigint COMMENT '超时时间',
    `create_time`       bigint COMMENT '创建时间',
    `modify_time`       bigint COMMENT '修改时间',
    `delete_time`       bigint COMMENT '删除时间',
    `remark`            varchar(255) COMMENT '备注',
    `delete_remark`     varchar(255) COMMENT '删除备注'
);

CREATE TABLE `t_team`
(
    `id`            int PRIMARY KEY AUTO_INCREMENT COMMENT '队伍id',
    `group_id`      bigint COMMENT '群id',
    `user_id`       bigint COMMENT '用户id',
    `team_client` int comment '0-旗舰 1-无界',
    `team_name`     varchar(64) COMMENT '队伍名称',
    `team_desc`     varchar(255) COMMENT '队伍描述',
    `category`      int COMMENT '队伍类别：1-22，2-33，3-55',
    `members_count` int COMMENT '当前队伍人数',
    `members_max`   int COMMENT '队伍人数上限',
    `team_state`    int COMMENT '求职状态：0-创建、1-组队中、3-取消、4-关闭、9-删除',
    `expire_time`   bigint COMMENT '超时时间',
    `create_time`   bigint COMMENT '创建时间',
    `modify_time`   bigint COMMENT '修改时间',
    `delete_time`   bigint COMMENT '删除时间',
    `remark`        varchar(255) COMMENT '备注',
    `delete_remark` varchar(255) COMMENT '删除备注'
);

CREATE TABLE `t_team_game_character`
(
    `id`            int PRIMARY KEY AUTO_INCREMENT COMMENT '关联id',
    `team_id`       int COMMENT '队伍id',
    `gc_id`         int COMMENT 'game_character的id',
    `del_state`     int COMMENT '删除状态：0-未删除、1-删除',
    `create_time`   bigint COMMENT '创建时间',
    `delete_time`   bigint COMMENT '删除时间',
    `delete_remark` varchar(255) COMMENT '删除备注'
);

CREATE TABLE `t_user_black`
(
    `id`            int PRIMARY KEY AUTO_INCREMENT COMMENT '关联id',
    `user_id`       int COMMENT '用户id',
    `uid`           varchar(32) COMMENT '游戏角色id',
    `server_id`     int COMMENT '服务器id',
    `gc_name`       varchar(32) COMMENT '角色名称',
    `del_state`     int COMMENT '删除状态：0-未删除、1-删除',
    `create_time`   bigint COMMENT '创建时间',
    `delete_time`   bigint COMMENT '删除时间',
    `delete_remark` varchar(255) COMMENT '删除备注'
);

CREATE TABLE `sys_user`
(
    `id`              int PRIMARY KEY AUTO_INCREMENT COMMENT '系统用户id',
    `account`         varchar(32) COMMENT '账户',
    `avatar`          varchar(255) COMMENT '头像',
    `passwd`          varchar(255) COMMENT '登录密码',
    `email`           varchar(128) COMMENT '邮箱',
    `phone`           varchar(32) COMMENT '手机',
    `user_state`      int COMMENT '用户状态：0-创建、1-启用、2-禁用、9-删除',
    `create_time`     bigint COMMENT '创建时间',
    `last_login_time` bigint COMMENT '上次登录时间',
    `modify_time`     bigint COMMENT '修改时间',
    `delete_time`     bigint COMMENT '删除时间',
    `remark`          varchar(255) COMMENT '备注',
    `delete_remark`   varchar(255) COMMENT '删除备注'
);

CREATE TABLE `sys_role`
(
    `id`            int PRIMARY KEY AUTO_INCREMENT COMMENT '角色id',
    `role_name`     varchar(128) COMMENT '角色名称',
    `remark`        varchar(255) COMMENT '备注',
    `user_state`    int COMMENT '用户状态：0-创建、1-启用、2-禁用、9-删除',
    `create_time`   bigint COMMENT '创建时间',
    `modify_time`   bigint COMMENT '修改时间',
    `delete_time`   bigint COMMENT '删除时间',
    `delete_remark` varchar(255) COMMENT '删除备注'
);

CREATE TABLE `sys_permission`
(
    `id`            int PRIMARY KEY AUTO_INCREMENT COMMENT '权限id',
    `parent_id`     int COMMENT '上级id',
    `perm_name`     varchar(64) COMMENT '权限名称',
    `path`          varchar(255) COMMENT '对应路由',
    `component`     varchar(255) COMMENT '对应组件',
    `perm_mark`     varchar(255) COMMENT '权限标识',
    `icon`          varchar(255) COMMENT '图标',
    `sort`          int COMMENT '排序',
    `perm_state`    int COMMENT '权限状态：0-创建、1-启用、2-禁用、9-删除',
    `create_time`   bigint COMMENT '创建时间',
    `modify_time`   bigint COMMENT '修改时间',
    `delete_time`   bigint COMMENT '删除时间',
    `remark`        varchar(255) COMMENT '备注',
    `delete_remark` varchar(255) COMMENT '删除备注'
);

CREATE TABLE `sys_user_role`
(
    `id`            int PRIMARY KEY AUTO_INCREMENT COMMENT '关联id',
    `user_id`       int COMMENT '用户id',
    `role_id`       int COMMENT '角色id',
    `del_state`     int COMMENT '删除状态：0-未删除、1-删除',
    `create_time`   bigint COMMENT '创建时间',
    `delete_time`   bigint COMMENT '删除时间',
    `delete_remark` varchar(255) COMMENT '删除备注'
);

CREATE TABLE `sys_role_perm`
(
    `id`            int PRIMARY KEY AUTO_INCREMENT COMMENT '关联id',
    `role_id`       int COMMENT '角色id',
    `perm_id`       int COMMENT '权限id',
    `del_state`     int COMMENT '删除状态：0-未删除、1-删除',
    `create_time`   bigint COMMENT '创建时间',
    `delete_time`   bigint COMMENT '删除时间',
    `delete_remark` varchar(255) COMMENT '删除备注'
);

CREATE TABLE `sys_word_mapping` (
    `id`             INT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    `core_word`      VARCHAR(100) NOT NULL COMMENT '核心词（系统标准词）',
    `synonym_word`   VARCHAR(100) NOT NULL COMMENT '同义词（外部输入词）',
    `context_type`   VARCHAR(50) DEFAULT NULL COMMENT '上下文类型（可选，如模块或类别：server, user, bot）',
    `priority`       INT DEFAULT 0 COMMENT '优先级，数值越高优先匹配（解决多义词问题）',
    `is_enabled`     INT DEFAULT 1 COMMENT '是否启用：1启用，0禁用',
    `modify_time`   bigint COMMENT '修改时间',
    `del_state`     int DEFAULT 0 COMMENT '删除状态：0-未删除、1-删除',
    `create_time`   bigint COMMENT '创建时间',
    `delete_time`   bigint COMMENT '删除时间',
    `delete_remark` varchar(255) COMMENT '删除备注',
    UNIQUE KEY `uk_synonym_word_context` (`core_word`, `synonym_word`, `context_type`)
) COMMENT='同义词与核心词映射表';

CREATE TABLE `t_scheduled_task` (
    `id`                INT PRIMARY KEY AUTO_INCREMENT COMMENT '任务ID',
    `task_code`         VARCHAR(64) NOT NULL COMMENT '任务唯一编码（英文标识，用于Redis和系统识别）',
    `task_name`         VARCHAR(128) NOT NULL COMMENT '任务名称（便于管理）',
    `component_name`    VARCHAR(128) NOT NULL COMMENT 'Spring组件名称（BeanName或Service名称）',
    `task_params`       TEXT COMMENT '任务参数（JSON格式）',
    `interval_seconds`  INT DEFAULT 0 COMMENT '执行间隔（秒）',
    `valid_days`        VARCHAR(128) DEFAULT NULL COMMENT '允许执行的星期（以逗号分隔：MONDAY,THURSDAY）',
    `active_start_time` VARCHAR(16) DEFAULT NULL COMMENT '每日激活开始时间（如08:00，可为空）',
    `active_end_time`   VARCHAR(16) DEFAULT NULL COMMENT '每日激活结束时间（如23:00，可为空）',
    `cron_expr`         VARCHAR(64) DEFAULT NULL COMMENT '可选cron表达式（比interval更灵活）',
    `task_state`        INT DEFAULT 1 COMMENT '任务状态：0-禁用，1-启用',
    `task_type`         INT DEFAULT 1 COMMENT '任务类型：1-周期执行，2-临时执行',
    `last_execute_time` BIGINT DEFAULT NULL COMMENT '上次执行时间（时间戳）',
    `next_execute_time` BIGINT DEFAULT NULL COMMENT '下次计划执行时间（时间戳）',
    `remark`            VARCHAR(255) COMMENT '备注信息（任务说明等）',
    `create_time`       BIGINT COMMENT '创建时间',
    `modify_time`       BIGINT COMMENT '修改时间',
    `delete_time`       BIGINT COMMENT '删除时间',
    `del_state`         INT DEFAULT 0 COMMENT '删除状态：0-未删除，1-已删除',
    UNIQUE KEY `uk_task_code` (`task_code`)
) COMMENT='动态定时任务配置表';
