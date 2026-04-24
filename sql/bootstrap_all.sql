USE `jx3-jjcbot`;

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

SOURCE ./sql/jjcbot.sql;

-- 新库初始化后执行：兼容旧结构命名
ALTER TABLE t_command CHANGE COLUMN `trigger` `trigger_word` varchar(128);
ALTER TABLE t_command CHANGE COLUMN `bind_component` `bind_template` varchar(255);
ALTER TABLE t_command ADD COLUMN IF NOT EXISTS `output_type` int DEFAULT 1;
ALTER TABLE t_command ADD COLUMN IF NOT EXISTS `stage` int DEFAULT 1;

SOURCE ./sql/group.sql;
UPDATE t_group
SET group_state = 1,
    valid_begin_time = UNIX_TIMESTAMP('2020-01-01 00:00:00'),
    valid_end_time = UNIX_TIMESTAMP('2099-12-31 23:59:59'),
    modify_time = UNIX_TIMESTAMP(NOW())
WHERE out_group_id = '619226178';
SOURCE ./sql/scheduled.sql;
SOURCE ./sql/word.sql;
SOURCE ./sql/command_init_full.sql;
SOURCE ./sql/word_command_extra.sql;

SET FOREIGN_KEY_CHECKS = 1;
