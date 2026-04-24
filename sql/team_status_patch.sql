USE `jx3-jjcbot`;

-- Team status patch: use remark text to display "开打中" state in team list UI
-- No schema change required, this file is here for versioned maintenance.

UPDATE t_team
SET remark = '开打中'
WHERE team_state <> 9
  AND remark IS NULL
  AND 1 = 0;

