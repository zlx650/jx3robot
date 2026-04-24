USE `jx3-jjcbot`;

DELETE FROM `t_group` WHERE `out_group_id` = '619226178';

INSERT INTO `t_group` (
    `out_group_id`,
    `group_type`,
    `group_state`,
    `valid_begin_time`,
    `valid_end_time`,
    `create_time`,
    `modify_time`,
    `remark`
) VALUES
('619226178', 1, 1, UNIX_TIMESTAMP('2020-01-01 00:00:00'), UNIX_TIMESTAMP('2099-12-31 23:59:59'), UNIX_TIMESTAMP(NOW()), UNIX_TIMESTAMP(NOW()), '默认测试群');
