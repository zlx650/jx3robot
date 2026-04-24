USE `jx3-jjcbot`;

INSERT INTO `t_scheduled_task`
(`task_code`, `task_name`, `component_name`, `task_params`, `cron_expr`, `task_state`, `task_type`, `create_time`, `remark`)
VALUES
    (
        'server_status_push',
        '开服状态监测任务',
        'serverStatusTask',
        '{"server":"唯我独尊"}',
        '0/30 * * ? * MON,THU',
        1,
        1,
        UNIX_TIMESTAMP() * 1000,
        '仅在每周一与周四，每30秒检查一次服务器开服状态'
    )
ON DUPLICATE KEY UPDATE
    task_name = VALUES(task_name),
    component_name = VALUES(component_name),
    task_params = VALUES(task_params),
    cron_expr = VALUES(cron_expr),
    task_state = VALUES(task_state),
    task_type = VALUES(task_type),
    modify_time = UNIX_TIMESTAMP() * 1000,
    remark = VALUES(remark);

INSERT INTO `t_scheduled_task`
(`task_code`, `task_name`, `component_name`, `task_params`, `cron_expr`, `task_state`, `task_type`, `create_time`, `remark`)
VALUES
    (
        'game_character_refresh',
        '角色信息刷新任务',
        'gameCharacterRefresh',
        '{}',
        '0 0 12 ? * MON',
        1,
        1,
        UNIX_TIMESTAMP() * 1000,
        '每周一中午12点刷新游戏角色信息'
    )
ON DUPLICATE KEY UPDATE
    task_name = VALUES(task_name),
    component_name = VALUES(component_name),
    task_params = VALUES(task_params),
    cron_expr = VALUES(cron_expr),
    task_state = VALUES(task_state),
    task_type = VALUES(task_type),
    modify_time = UNIX_TIMESTAMP() * 1000,
    remark = VALUES(remark);

INSERT INTO `t_scheduled_task`
(`task_code`, `task_name`, `component_name`, `task_params`, `cron_expr`, `task_state`, `task_type`, `create_time`, `remark`)
VALUES
    (
        'wordMappingRefresh',
        '同义词映射刷新任务',
        'wordMappingRefresh',
        '{"type":["jx3_school","command"]}',
        '0 0 12 ? * MON',
        1,
        1,
        UNIX_TIMESTAMP() * 1000,
        '每周一中午12点刷新同义词映射缓存'
    )
ON DUPLICATE KEY UPDATE
    task_name = VALUES(task_name),
    component_name = VALUES(component_name),
    task_params = VALUES(task_params),
    cron_expr = VALUES(cron_expr),
    task_state = VALUES(task_state),
    task_type = VALUES(task_type),
    modify_time = UNIX_TIMESTAMP() * 1000,
    remark = VALUES(remark);
