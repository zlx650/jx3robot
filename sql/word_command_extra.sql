USE `jx3-jjcbot`;

-- Extra command synonyms for new/optimized commands
INSERT INTO sys_word_mapping (core_word, synonym_word, context_type, priority, create_time)
VALUES
('帮助', '/帮助', 'command', 1, UNIX_TIMESTAMP()*1000),
('帮助', '菜单', 'command', 1, UNIX_TIMESTAMP()*1000),

('角色信息', '玩家信息', 'command', 1, UNIX_TIMESTAMP()*1000),
('角色信息', '/玩家信息', 'command', 1, UNIX_TIMESTAMP()*1000),
('角色信息', '查看玩家信息', 'command', 1, UNIX_TIMESTAMP()*1000),

('求职成功', '组队成功', 'command', 1, UNIX_TIMESTAMP()*1000),
('求职成功', '/求职成功', 'command', 1, UNIX_TIMESTAMP()*1000),

('创建33队伍', '创建33', 'command', 1, UNIX_TIMESTAMP()*1000),
('创建55队伍', '创建55', 'command', 1, UNIX_TIMESTAMP()*1000),

('开打', '开车', 'command', 1, UNIX_TIMESTAMP()*1000),
('开打', '/开打', 'command', 1, UNIX_TIMESTAMP()*1000)
ON DUPLICATE KEY UPDATE
    priority = VALUES(priority);

