package cn.weirdsky.jx3.jjcbot.service.impl;

import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;

import cn.weirdsky.jx3.jjcbot.mapper.GameCharacterMapper;
import cn.weirdsky.jx3.jjcbot.mapper.TeamGameCharacterMapper;
import cn.weirdsky.jx3.jjcbot.mapper.TeamMapper;
import cn.weirdsky.jx3.jjcbot.pojo.GameCharacter;
import cn.weirdsky.jx3.jjcbot.pojo.Team;
import cn.weirdsky.jx3.jjcbot.pojo.TeamGameCharacter;
import cn.weirdsky.jx3.jjcbot.service.ITeamService;
import cn.weirdsky.jx3.jjcbot.to.*;
import cn.weirdsky.jx3.jjcbot.vo.TeamVO;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.HashSet;
import java.util.List;


/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author zhut
 * @since 2025-05-19
 */
@Service
public class TeamServiceImpl implements ITeamService {


    @Resource
    private TeamMapper teamMapper;

    @Resource
    private TeamGameCharacterMapper teamGameCharacterMapper;

    @Resource
    private GameCharacterMapper gameCharacterMapper;


    @Override
    public CreateTeam CreateTeam2Group(long groupId, long userId, int mode, String teamName, String desc, String gcName, String server, int teamClient) {
        CreateTeam createTeam = new CreateTeam();
        createTeam.setCode(false);
        int memberMax = memberMax(mode);
        boolean b = CreateTeam(groupId, userId, mode, teamName, desc, gcName, server, memberMax, teamClient);
        createTeam.setCode(b);
        if (createTeam.isCode()) {
            createTeam.setMsg("队伍：" + teamName + "创建成功");
            return createTeam;
        } else {
            createTeam.setMsg("队伍创建失败");
            return createTeam;
        }
    }

    @Override
    public CreateTeam CreateTeam2Group(long groupId, long userId, int mode, String teamName, String desc, String gcName, String server) {
        CreateTeam createTeam = new CreateTeam();
        createTeam.setCode(false);
        int memberMax = memberMax(mode);
        boolean b = CreateTeam(groupId, userId, mode, teamName, desc, gcName, server, memberMax, 0);
        createTeam.setCode(b);
        if (createTeam.isCode()) {
            createTeam.setMsg("队伍：" + teamName + "创建成功");
            return createTeam;
        } else {
            createTeam.setMsg("队伍创建失败");
            return createTeam;
        }
    }

    @Override
    public CreateTeam CreateTeam2Group(long groupId, long userId, int mode, String teamName, String desc, int teamClient) {
        CreateTeam createTeam = new CreateTeam();
        createTeam.setCode(false);
        int memberMax = memberMax(mode);
        boolean b = CreateTeam(groupId, userId, mode, teamName, desc, null, null, memberMax, teamClient);
        createTeam.setCode(b);
        if (createTeam.isCode()) {
            createTeam.setMsg("队伍：" + teamName + "创建成功");
            return createTeam;
        } else {
            createTeam.setMsg("队伍创建失败");
            return createTeam;
        }
    }

    @Override
    public CreateTeam CreateTeam2Group(long groupId, long userId, int mode, String teamName, String desc) {
        CreateTeam createTeam = new CreateTeam();
        createTeam.setCode(false);
        int memberMax = memberMax(mode);
        boolean b = CreateTeam(groupId, userId, mode, teamName, desc, null, null, memberMax, 0);
        createTeam.setCode(b);
        if (createTeam.isCode()) {
            createTeam.setMsg("队伍：" + teamName + "创建成功");
            return createTeam;
        } else {
            createTeam.setMsg("队伍创建失败");
            return createTeam;
        }
    }

    @Override
    public CreateTeam CreateTeam2Group(long groupId, long userId, int mode, String desc, int teamClient) {
        CreateTeam createTeam = new CreateTeam();
        createTeam.setCode(false);
        int memberMax = memberMax(mode);
        String teamName = "名剑大会" + mode + "队伍";
        boolean b = CreateTeam(groupId, userId, mode, teamName, desc, null, null, memberMax, teamClient);
        Team team = RenameTeam(groupId, userId, teamName);
        createTeam.setCode(b);
        if (team != null) {
            createTeam.setMsg("队伍：" + team.getTeamName() + "创建成功");
            return createTeam;
        } else {
            createTeam.setMsg("队伍创建失败");
            return createTeam;
        }
    }

    @Override
    public CreateTeam CreateTeam2Group(long groupId, long userId, int mode, String desc) {
        CreateTeam createTeam = new CreateTeam();
        createTeam.setCode(false);
        int memberMax = memberMax(mode);
        if (memberMax == 0) {
            return createTeam;
        }
        String teamName = "名剑大会" + mode + "队伍";
        boolean b = CreateTeam(groupId, userId, mode, teamName, desc, null, null, memberMax, 0);
        Team team = RenameTeam(groupId, userId, teamName);
        createTeam.setCode(b);
        if (team != null) {
            createTeam.setMsg("队伍：" + team.getTeamName() + "创建成功");
            return createTeam;
        } else {
            createTeam.setMsg("队伍创建失败");
            return createTeam;
        }
    }

    @Override
    public CreateTeam CreateTeam2Group(long groupId, long userId, String desc) {
        CreateTeam createTeam = new CreateTeam();
        createTeam.setCode(false);
        int mode = 33;
        int memberMax = memberMax(mode);
        if (memberMax == 0) {
            return createTeam;
        }
        String teamName = "名剑大会" + mode + "队伍";
        boolean b = CreateTeam(groupId, userId, mode, teamName, desc, null, null, memberMax, 0);
        Team team = RenameTeam(groupId, userId, teamName);
        createTeam.setCode(b);
        if (team != null) {
            createTeam.setMsg("队伍：" + team.getTeamName() + "创建成功");
            return createTeam;
        } else {
            createTeam.setMsg("队伍创建失败");
            return createTeam;
        }
    }

    @Override
    public ChangeTeam ChangeTeamByName(long groupId, long userId, String teamName, String desc) {
        ChangeTeam changeTeam = new ChangeTeam();
        changeTeam.setCode(false);
        QueryWrapper<Team> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("team_name", teamName)
                .eq("group_id", groupId)
                .eq("user_id", userId)
                .ne("team_state", 9);
        List<Team> teams = teamMapper.selectList(queryWrapper);
        if (teams.size() == 1) {
            Team team = teams.getFirst();
            team.setTeamDesc(desc);
            team.setModifyTime(Long.parseLong(DateUtil.format(new Date(), DatePattern.PURE_DATETIME_PATTERN)));
            int update = teamMapper.updateById(team);
            if (update <= 0) {
                changeTeam.setMsg("修改队伍描述失败");
                return changeTeam;
            }
        } else {
            changeTeam.setMsg("没有找到队伍或非创建者");
            return changeTeam;
        }
        changeTeam.setCode(true);
        changeTeam.setMsg("修改" + teamName + "队伍的描述为：" + desc);
        return changeTeam;
    }

    @Override
    public TeamList GetTeamListNoMode(long groupId) {
        TeamList teamList = new TeamList();
        List<TeamVO> teamVOList = GetTeamList(groupId, 0);

        teamList.setCode(true);
        teamList.setData(teamVOList);
        teamList.setMsg("获取队伍列表成功");
        return teamList;
    }

    @Override
    public TeamList GetTeamListWithMode(long groupId, int mode) {
        TeamList teamList = new TeamList();
        List<TeamVO> teamVOList = GetTeamList(groupId, mode);

        teamList.setCode(true);
        teamList.setData(teamVOList);
        teamList.setMsg("获取" + mode + "队伍列表成功");
        return teamList;
    }

    @Override
    public JoinTeam JoinTeamByName(long groupId, long userId, String teamName) {
        JoinTeam joinTeam = new JoinTeam();
        joinTeam.setCode(false);
        QueryWrapper<Team> teamQueryWrapper = new QueryWrapper<>();
        teamQueryWrapper.eq("group_id", groupId)
                .eq("team_name", teamName)
                .ne("team_state", 9);
        List<Team> teams = teamMapper.selectList(teamQueryWrapper);
        if (teams.size() != 1) {
            joinTeam.setMsg("没有找到队伍");
            return joinTeam;
        }
        Team team = teams.getFirst();
        if (team.getMembersCount() >= team.getMembersMax()) {
            joinTeam.setMsg("队伍已满");
            return joinTeam;
        }
        QueryWrapper<GameCharacter> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("group_id", groupId)
                .eq("user_id", userId)
                .eq("default_gc", 1)
                .ne("gc_state", 9);
        List<GameCharacter> gameCharacters = gameCharacterMapper.selectList(queryWrapper);
        if (gameCharacters.size() != 1) {
            joinTeam.setMsg("没有找到绑定的默认角色");
            return joinTeam;
        }
        QueryWrapper<TeamGameCharacter> teamGameCharacterQueryWrapper = new QueryWrapper<>();
        teamGameCharacterQueryWrapper.eq("team_id", team.getId())
                .eq("gc_id", gameCharacters.getFirst().getId())
                .ne("del_state", 1);
        List<TeamGameCharacter> teamGameCharacters = teamGameCharacterMapper.selectList(teamGameCharacterQueryWrapper);
        if (!teamGameCharacters.isEmpty()) {
            joinTeam.setMsg("角色已加入队伍");
            return joinTeam;
        }
        GameCharacter gameCharacter = gameCharacters.getFirst();
        team.setMembersCount(team.getMembersCount() + 1);
        TeamGameCharacter teamGameCharacter = new TeamGameCharacter();
        teamGameCharacter.setTeamId(team.getId());
        teamGameCharacter.setGcId(gameCharacter.getId());
        teamGameCharacter.setCreateTime(Long.parseLong(DateUtil.format(new Date(), DatePattern.PURE_DATETIME_PATTERN)));
        teamGameCharacter.setDelState(0);
        int insert = teamGameCharacterMapper.insert(teamGameCharacter);
        int update = teamMapper.updateById(team);
        if (insert <= 0 || update <= 0) {
            joinTeam.setMsg("加入队伍失败");
            return joinTeam;
        }
        joinTeam.setMsg("加入 " + team.getTeamName() + " 队伍成功 \n队长请注意！");
        joinTeam.setUserId(team.getUserId());
        joinTeam.setCode(true);
        return joinTeam;
    }

    @Override
    public DelMember DelMemberFromTeam(long groupId, long userId, String gcName) {
        DelMember delMember = new DelMember();
        delMember.setCode(false);
        QueryWrapper<Team> teamQueryWrapper = new QueryWrapper<>();
        teamQueryWrapper.eq("group_id", groupId)
                .eq("user_id", userId)
                .ne("team_state", 9);
        List<Team> teams = teamMapper.selectList(teamQueryWrapper);
        if (teams.isEmpty()) {
            delMember.setMsg("没有找到队伍");
            return delMember;
        } else if (teams.size() != 1) {
            delMember.setMsg("找到多个队伍，请选择指定队伍");
            return delMember;
        }
        Team team = teams.getFirst();
        delMember = DeleteMemberCommon(team, gcName);
        return delMember;
    }

    @Override
    public DelMember DelMemberFromTeam(long groupId, long userId, String teamName, String gcName) {
        DelMember delMember = new DelMember();
        delMember.setCode(false);
        QueryWrapper<Team> teamQueryWrapper = new QueryWrapper<>();
        teamQueryWrapper.eq("group_id", groupId)
                .eq("user_id", userId)
                .eq("team_name", teamName)
                .ne("team_state", 9);
        List<Team> teams = teamMapper.selectList(teamQueryWrapper);
        if (teams.size() != 1) {
            delMember.setMsg("没有找到队伍，或找到多个队伍");
            return delMember;
        }
        Team team = teams.getFirst();
        delMember = DeleteMemberCommon(team, gcName);
        return delMember;
    }

    @Override
    public HoldSpot HoldSpot2Team(long groupId, long userId, String gcName) {
        HoldSpot holdSpot = new HoldSpot();
        holdSpot.setCode(false);
        QueryWrapper<Team> teamQueryWrapper = new QueryWrapper<>();
        teamQueryWrapper.eq("group_id", groupId)
                .eq("user_id", userId)
                .ne("team_state", 9);
        List<Team> teams = teamMapper.selectList(teamQueryWrapper);
        if (teams.isEmpty()) {
            holdSpot.setMsg("没有找到队伍");
            return holdSpot;
        } else if (teams.size() != 1) {
            holdSpot.setMsg("找到多个队伍，请选择指定队伍");
            return holdSpot;
        }
        holdSpot = HoldSpotCommon(teams.getFirst(), gcName);
        return holdSpot;
    }

    @Override
    public HoldSpot HoldSpot2Team(long groupId, long userId, String teamName, String gcName) {
        HoldSpot holdSpot = new HoldSpot();
        holdSpot.setCode(false);
        QueryWrapper<Team> teamQueryWrapper = new QueryWrapper<>();
        teamQueryWrapper.eq("group_id", groupId)
                .eq("user_id", userId)
                .eq("team_name", teamName)
                .ne("team_state", 9);
        List<Team> teams = teamMapper.selectList(teamQueryWrapper);
        if (teams.size() != 1) {
            holdSpot.setMsg("没有找到队伍，或找到多个队伍");
            return holdSpot;
        }
        holdSpot = HoldSpotCommon(teams.getFirst(), gcName);
        return holdSpot;
    }

    @Override
    public DeleteTeam DeleteTeamByName(long groupId, long userId, String teamName) {
        DeleteTeam deleteTeam = new DeleteTeam();
        deleteTeam.setCode(false);
        QueryWrapper<Team> teamQueryWrapper = new QueryWrapper<>();
        teamQueryWrapper.eq("group_id", groupId)
                .eq("user_id", userId)
                .eq("team_name", teamName)
                .ne("team_state", 9);
        List<Team> teams = teamMapper.selectList(teamQueryWrapper);
        if (teams.size() != 1) {
            deleteTeam.setMsg("没有找到以你为领导的队伍");
            return deleteTeam;
        }
        Team team = teams.getFirst();
        team.setTeamState(9);
        team.setDeleteRemark("用户主动删除");
        team.setDeleteTime(Long.parseLong(DateUtil.format(new Date(), DatePattern.PURE_DATETIME_PATTERN)));
        int update = teamMapper.updateById(team);
        if (update <= 0) {
            deleteTeam.setMsg("解散队伍失败");
            return deleteTeam;
        }
        QueryWrapper<TeamGameCharacter> teamGameCharacterQueryWrapper = new QueryWrapper<>();
        teamGameCharacterQueryWrapper.eq("team_id", team.getId())
                .ne("del_state", 1);
        List<TeamGameCharacter> teamGameCharacters = teamGameCharacterMapper.selectList(teamGameCharacterQueryWrapper);
        int update1 = 0;
        for (TeamGameCharacter teamGameCharacter : teamGameCharacters) {
            teamGameCharacter.setDelState(1);
            teamGameCharacter.setDeleteTime(Long.parseLong(DateUtil.format(new Date(), DatePattern.PURE_DATETIME_PATTERN)));
            int i = teamGameCharacterMapper.updateById(teamGameCharacter);
            update1 += i;
        }
        if (update1 <= 0) {
            team.setTeamState(1);
            team.setDeleteRemark("");
            int i = teamMapper.updateById(team);
            if (i <= 0) {
                deleteTeam.setMsg("出现异常时，还原解散队伍失败");
                return deleteTeam;
            }
            deleteTeam.setMsg("解散队伍失败");
            return deleteTeam;
        }
        QueryWrapper<GameCharacter> gameCharacterQueryWrapper = new QueryWrapper<>();
        gameCharacterQueryWrapper.in("id", teamGameCharacters.stream().map(TeamGameCharacter::getGcId).toList())
                .ne("gc_state",9);
        List<GameCharacter> gameCharacters = gameCharacterMapper.selectList(gameCharacterQueryWrapper);
        deleteTeam.setData(gameCharacters);
        deleteTeam.setCode(true);
        deleteTeam.setMsg("解散队伍成功");
        return deleteTeam;
    }

    @Override
    public DeleteTeam DeleteTeamNoArg(long groupId) {
        DeleteTeam deleteTeam = new DeleteTeam();
        QueryWrapper<Team> teamQueryWrapper = new QueryWrapper<>();
        teamQueryWrapper.eq("group_id", groupId)
                .ne("team_state", 9);
        List<Team> teams = teamMapper.selectList(teamQueryWrapper);
        if (!teams.isEmpty()) {
            teams.forEach(team -> {
                team.setTeamState(9);
                team.setDeleteRemark("群管理员统一删除群内所有队伍");
                int update = teamMapper.updateById(team);
                if (update > 0) {
                    UpdateWrapper<TeamGameCharacter> teamGameCharacterUpdateWrapper = new UpdateWrapper<>();
                    teamGameCharacterUpdateWrapper.eq("team_id", team.getId())
                            .ne("del_state", 1)
                            .set("del_state", 1)
                            .set("delete_time", Long.parseLong(DateUtil.format(new Date(), DatePattern.PURE_DATETIME_PATTERN)))
                            .set("delete_remark", "群管理员统一删除群内所有队伍");
                    int update1 = teamGameCharacterMapper.update(teamGameCharacterUpdateWrapper);
                }
            });
        }
        deleteTeam.setCode(true);
        deleteTeam.setMsg("删除群内所有队伍成功，共删除" + teams.size() + "个");
        return deleteTeam;
    }

    @Override
    public DeleteTeam DeleteAllTeam() {
        DeleteTeam deleteTeam = new DeleteTeam();
        UpdateWrapper<Team> teamUpdateWrapper = new UpdateWrapper<>();
        teamUpdateWrapper.ne("team_state", 9)
                .set("team_state", 9)
                .set("delete_time", Long.parseLong(DateUtil.format(new Date(), DatePattern.PURE_DATETIME_PATTERN)))
                .set("delete_remark", "管理员统一删除所有队伍");
        int update = teamMapper.update(teamUpdateWrapper);
        UpdateWrapper<TeamGameCharacter> teamGameCharacterUpdateWrapper = new UpdateWrapper<>();
        teamGameCharacterUpdateWrapper.ne("del_state", 1)
                .set("del_state", 1)
                .set("delete_time", Long.parseLong(DateUtil.format(new Date(), DatePattern.PURE_DATETIME_PATTERN)))
                .set("delete_remark", "管理员统一删除所有队伍");
        int update1 = teamGameCharacterMapper.update(teamGameCharacterUpdateWrapper);
        deleteTeam.setCode(true);
        deleteTeam.setMsg("删除所有队伍成功，共删除" + update + "个");
        return deleteTeam;
    }

    @Override
    public LeaveTeam LeaveTeamByName(long groupId, long userId, String teamName) {
        LeaveTeam leaveTeam = new LeaveTeam();
        leaveTeam.setCode(false);
        QueryWrapper<Team> teamQueryWrapper = new QueryWrapper<>();
        teamQueryWrapper.eq("group_id", groupId)
                .eq("team_name", teamName)
                .ne("team_state", 9);
        List<Team> teams = teamMapper.selectList(teamQueryWrapper);
        if (teams.isEmpty()) {
            leaveTeam.setMsg("没有找到队伍");
            return leaveTeam;
        }
        Team team = teams.getFirst();
        if (team.getUserId() == userId) {
            leaveTeam.setMsg("你是队伍的创建者，请用解散队伍");
            return leaveTeam;
        }
        QueryWrapper<TeamGameCharacter> teamGameCharacterQueryWrapper = new QueryWrapper<>();
        teamGameCharacterQueryWrapper.eq("team_id", team.getId())
                .ne("del_state", 1);
        List<TeamGameCharacter> teamGameCharacters = teamGameCharacterMapper.selectList(teamGameCharacterQueryWrapper);
        QueryWrapper<GameCharacter> gameCharacterQueryWrapper = new QueryWrapper<>();
        gameCharacterQueryWrapper
                .eq("user_id", userId)
                .ne("gc_state", 9);
        List<GameCharacter> gameCharacters = gameCharacterMapper.selectList(gameCharacterQueryWrapper);
        List<Integer> gcids = gameCharacters.stream()
                .map(GameCharacter::getId).toList();
        List<TeamGameCharacter> teamGameCharacterList = teamGameCharacters.stream()
                .filter(tgc -> gcids.contains(tgc.getGcId())).toList();
        if (teamGameCharacterList.isEmpty()) {
            leaveTeam.setMsg("你没有加入该队伍");
            return leaveTeam;
        }
        TeamGameCharacter teamGameCharacter = teamGameCharacterList.getFirst();
        teamGameCharacter.setDelState(1);
        teamGameCharacter.setDeleteTime(Long.parseLong(DateUtil.format(new Date(), DatePattern.PURE_DATETIME_PATTERN)));
        teamGameCharacter.setDeleteRemark("用户主动离开队伍");
        int i = teamGameCharacterMapper.updateById(teamGameCharacter);
        if (i <= 0) {
            leaveTeam.setMsg("你离开队伍失败");
            return leaveTeam;
        }
        team.setMembersCount(team.getMembersCount() - 1);
        team.setModifyTime(Long.parseLong(DateUtil.format(new Date(), DatePattern.PURE_DATETIME_PATTERN)));
        int i1 = teamMapper.updateById(team);
        if (i1 <= 0) {
            teamGameCharacter.setDelState(0);
            int i2 = teamGameCharacterMapper.updateById(teamGameCharacter);
            if (i2 <= 0) {
                leaveTeam.setMsg("你离开队伍失败后还原关联失败");
                return leaveTeam;
            }
            leaveTeam.setMsg("你离开队伍失败");
            return leaveTeam;
        }
        leaveTeam.setCode(true);
        leaveTeam.setMsg("你离开队伍成功，队长请注意");
        leaveTeam.setData(team.getUserId());
        return leaveTeam;
    }

    private HoldSpot HoldSpotCommon(Team team, String gcName) {
        HoldSpot holdSpot = new HoldSpot();
        holdSpot.setCode(false);
        if (team.getMembersCount() >= team.getMembersMax()) {
            holdSpot.setMsg("队伍已满");
            return holdSpot;
        }
        QueryWrapper<TeamGameCharacter> teamGameCharacterQueryWrapper = new QueryWrapper<>();
        teamGameCharacterQueryWrapper.eq("team_id", team.getId())
                .ne("del_state", 1);
        List<TeamGameCharacter> teamGameCharacters = teamGameCharacterMapper.selectList(teamGameCharacterQueryWrapper);
        List<Integer> gcIds = teamGameCharacters.stream().map(TeamGameCharacter::getGcId).toList();
        QueryWrapper<GameCharacter> queryWrapper = new QueryWrapper<>();
        queryWrapper.in("id", gcIds)
                .ne("gc_state", 9);
        List<GameCharacter> gameCharacters = gameCharacterMapper.selectList(queryWrapper);
        gameCharacters = gameCharacters.stream().filter(gc -> gc.getGcName().equals(gcName)).toList();
        if (!gameCharacters.isEmpty()) {
            holdSpot.setMsg("该角色已加入队伍");
            return holdSpot;
        }
        GameCharacter gameCharacter = new GameCharacter();
        gameCharacter.setGcName(gcName);
        gameCharacter.setGcState(8);
        gameCharacter.setCreateTime(Long.parseLong(DateUtil.format(new Date(), DatePattern.PURE_DATETIME_PATTERN)));
        int insert = gameCharacterMapper.insert(gameCharacter);
        if (insert <= 0) {
            holdSpot.setMsg("创建占坑角色失败");
        }
        TeamGameCharacter teamGameCharacter = new TeamGameCharacter();
        teamGameCharacter.setTeamId(team.getId());
        teamGameCharacter.setGcId(gameCharacter.getId());
        teamGameCharacter.setCreateTime(Long.parseLong(DateUtil.format(new Date(), DatePattern.PURE_DATETIME_PATTERN)));
        teamGameCharacter.setDelState(0);
        int insert2 = teamGameCharacterMapper.insert(teamGameCharacter);
        if (insert2 <= 0) {
            gameCharacter.setGcState(9);
            gameCharacter.setDeleteRemark("占坑失败导致删除");
            gameCharacter.setDeleteTime(Long.parseLong(DateUtil.format(new Date(), DatePattern.PURE_DATETIME_PATTERN)));
            int update = gameCharacterMapper.updateById(gameCharacter);
            if (update <= 0) {
                holdSpot.setMsg("占坑角色关联创建失败后删除占坑角色失败");
                return holdSpot;
            }
            holdSpot.setMsg("创建占坑角色与队伍关联失败");
        }
        team.setMembersCount(team.getMembersCount() + 1);
        int update1 = teamMapper.updateById(team);
        if (update1 <= 0) {
            gameCharacter.setGcState(9);
            gameCharacter.setDeleteRemark("占坑失败导致删除");
            gameCharacter.setDeleteTime(Long.parseLong(DateUtil.format(new Date(), DatePattern.PURE_DATETIME_PATTERN)));
            int update = gameCharacterMapper.updateById(gameCharacter);
            if (update <= 0) {
                teamGameCharacter.setDelState(1);
                int update2 = teamGameCharacterMapper.updateById(teamGameCharacter);
                if (update2 <= 0) {
                    holdSpot.setMsg("占坑失败后删除占坑角色与队伍关联失败，且删除占坑角色也失败");
                    return holdSpot;
                }
                holdSpot.setMsg("占坑失败后删除占坑角色失败");
                return holdSpot;
           }
        }
        holdSpot.setCode(true);
        holdSpot.setMsg("占坑成功，角色：" + gameCharacter.getGcName() + "已加入队伍：" + team.getTeamName());
        return holdSpot;
    }

    private DelMember DeleteMemberCommon(Team team, String gcName) {
        DelMember delMember = new DelMember();
        delMember.setData(0);
        delMember.setCode(false);
        QueryWrapper<TeamGameCharacter> teamGameCharacterQueryWrapper = new QueryWrapper<>();
        teamGameCharacterQueryWrapper.eq("team_id", team.getId())
                .ne("del_state", 1);
        List<TeamGameCharacter> teamGameCharacters = teamGameCharacterMapper.selectList(teamGameCharacterQueryWrapper);
        if (teamGameCharacters.isEmpty()) {
            delMember.setMsg("没有你队伍的成员");
            return delMember;
        }
        QueryWrapper<GameCharacter> gameCharacterQueryWrapper = new QueryWrapper<>();
        gameCharacterQueryWrapper.in("id", teamGameCharacters.stream().map(TeamGameCharacter::getGcId).toList())
                .ne("gc_state", 9);
        List<GameCharacter> gameCharacters = gameCharacterMapper.selectList(gameCharacterQueryWrapper);
        if (gameCharacters.isEmpty()) {
            delMember.setMsg("队伍中不存在成员");
            return delMember;
        }
        gameCharacters = gameCharacters.stream().filter(gc -> gc.getGcName().equals(gcName)).toList();
        if (gameCharacters.isEmpty()) {
            delMember.setMsg("队伍中不存在你要删除的成员");
            return delMember;
        }
        long gcId = gameCharacters.getFirst().getId();
        TeamGameCharacter teamGameCharacter = teamGameCharacters.stream().filter(tgc -> tgc.getGcId() == gcId).findFirst().get();
        teamGameCharacter.setDelState(1);
        teamGameCharacter.setDeleteTime(Long.parseLong(DateUtil.format(new Date(), DatePattern.PURE_DATETIME_PATTERN)));
        teamGameCharacter.setDeleteRemark("删除成员");
        int update = teamGameCharacterMapper.updateById(teamGameCharacter);
        if (update <= 0) {
            delMember.setMsg("删除成员失败");
            return delMember;
        }
        team.setMembersCount(team.getMembersCount() - 1);
        int update1 = teamMapper.updateById(team);
        if (update1 <= 0) {
            teamGameCharacter.setDelState(0);
            int update2 = teamGameCharacterMapper.updateById(teamGameCharacter);
            if (update2 <= 0) {
                delMember.setMsg("删除成员失败，还原删除失败");
            }
            delMember.setMsg("删除成员失败");
            return delMember;
        }
        QueryWrapper<GameCharacter> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("id", teamGameCharacter.getGcId())
                .ne("gc_state", 9);
        GameCharacter gameCharacter = gameCharacterMapper.selectOne(queryWrapper);
        if (gameCharacter.getGcState() != 8){
            delMember.setData(gameCharacter.getUserId());
        } else {
            gameCharacter.setGcState(9);
            gameCharacter.setDeleteRemark("删除占坑成员");
            gameCharacter.setDeleteTime(Long.parseLong(DateUtil.format(new Date(), DatePattern.PURE_DATETIME_PATTERN)));
            int i = gameCharacterMapper.updateById(gameCharacter);
            if (i <= 0) {
                delMember.setMsg("删除占坑成员失败");
                return delMember;
            }
        }
        delMember.setCode(true);
        delMember.setMsg("删除成员 " + gcName + " 成功");
        return delMember;
    }

    private Team RenameTeam(long groupId, long userId, String teamName) {
        QueryWrapper<Team> teamQueryWrapper = new QueryWrapper<>();
        teamQueryWrapper.eq("team_name", teamName)
                .eq("group_id", groupId)
                .eq("user_id", userId)
                .ne("team_state", 9);
        Team team = teamMapper.selectOne(teamQueryWrapper);
        if (team == null) {
            return null;
        }

        QueryWrapper<Team> activeTeamsQuery = new QueryWrapper<>();
        activeTeamsQuery.eq("group_id", groupId)
                .ne("team_state", 9)
                .likeRight("team_name", teamName);
        List<Team> activeTeams = teamMapper.selectList(activeTeamsQuery);

        HashSet<Integer> used = new HashSet<>();
        for (Team t : activeTeams) {
            if (t.getId() == team.getId()) {
                continue;
            }
            Integer suffix = parseAutoTeamSuffix(t.getTeamName(), teamName);
            if (suffix != null && suffix > 0) {
                used.add(suffix);
            }
        }

        int seq = 1;
        while (used.contains(seq)) {
            seq++;
        }

        team.setTeamName(teamName + seq);
        int i = teamMapper.updateById(team);
        if (i <= 0) {
            return null;
        }
        return team;
    }

    private Integer parseAutoTeamSuffix(String teamName, String prefix) {
        if (teamName == null || prefix == null || !teamName.startsWith(prefix)) {
            return null;
        }
        String suffix = teamName.substring(prefix.length()).trim();
        if (!suffix.matches("\\d+")) {
            return null;
        }
        try {
            return Integer.parseInt(suffix);
        } catch (NumberFormatException ignored) {
            return null;
        }
    }

    private List<TeamVO> GetTeamList(long groupId, int mode) {
        QueryWrapper<Team> teamQueryWrapper = new QueryWrapper<>();
        teamQueryWrapper.eq("group_id", groupId)
                .ne("team_state", 9)
                .orderByAsc("modify_time");
        if (mode != 0) {
            teamQueryWrapper.eq("category", mode);
        }
        List<Team> teams = teamMapper.selectList(teamQueryWrapper);
        List<TeamVO> teamVOList;
        teamVOList = teams.stream()
                .map(team -> {
                    TeamVO teamVo = new TeamVO(team);
                    QueryWrapper<TeamGameCharacter> queryWrapper = new QueryWrapper<>();
                    queryWrapper.eq("team_id", team.getId())
                            .eq("del_state", 0);
                    List<TeamGameCharacter> teamGameCharacters = teamGameCharacterMapper.selectList(queryWrapper);
                    List<Integer> gcIds = teamGameCharacters.stream()
                            .map(TeamGameCharacter::getGcId)
                            .toList();
                    QueryWrapper<GameCharacter> GCqueryWrapper = new QueryWrapper<>();
                    GCqueryWrapper.in("id", gcIds)
                            .ne("gc_state", 9);
                    List<GameCharacter> gameCharacters = gameCharacterMapper.selectList(GCqueryWrapper);
                    teamVo.setGCs(gameCharacters);
                    return teamVo;
                }).toList();
        return teamVOList;
    }

    private int memberMax(int mode) {
        if (mode == 22) {
            return 2;
        } else if (mode == 33) {
            return 3;
        } else if (mode == 55) {
            return 5;
        } else {
            return 3;
        }
    }

    private GameCharacter getGameCharacter(long groupId, long userId, String name, String serverCode) {
        QueryWrapper<GameCharacter> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId)
                .eq("group_id", groupId)
                .eq("gc_name", name)
                .eq("server_code", serverCode)
                .ne("gc_state", 9);
        return gameCharacterMapper.selectOne(queryWrapper);
    }

    private GameCharacter getGameCharacter(long groupId, long userId) {
        QueryWrapper<GameCharacter> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId)
                .eq("group_id", groupId)
                .eq("default_gc", 1)
                .ne("gc_state", 9);
        return gameCharacterMapper.selectOne(queryWrapper);
    }

    private boolean CreateTeam(long groupId, long userId, int mode, String teamName, String desc, String gcName, String server, int memberMax, int teamClient) {
        QueryWrapper<Team> teamQueryWrapper = new QueryWrapper<>();
        teamQueryWrapper.eq("team_name", teamName)
                .eq("group_id", groupId)
                .ne("team_state", 9);
        List<Team> teams = teamMapper.selectList(teamQueryWrapper);
        if (!teams.isEmpty()) {
            return false;
        }
        Team team = new Team();
        team.setGroupId(groupId);
        team.setUserId(userId);
        team.setTeamName(teamName);
        team.setTeamDesc(desc);
        team.setCategory(mode);
        team.setTeamClient(teamClient);
        team.setMembersCount(1);
        team.setMembersMax(memberMax);
        team.setTeamState(1);
        team.setCreateTime(Long.parseLong(DateUtil.format(new Date(), DatePattern.PURE_DATETIME_PATTERN)));
        team.setModifyTime(Long.parseLong(DateUtil.format(new Date(), DatePattern.PURE_DATETIME_PATTERN)));
        team.setRemark("");
        int insert_team = teamMapper.insert(team);
        if (insert_team != 1) {
            return false;
        }
        TeamGameCharacter teamGameCharacter = new TeamGameCharacter();
        teamGameCharacter.setTeamId(team.getId());
        GameCharacter gameCharacter;
        if (gcName != null && server != null) {
            gameCharacter = getGameCharacter(groupId, userId, gcName, server);
        } else {
            gameCharacter = getGameCharacter(groupId, userId);
        }

        if (gameCharacter == null) {
            team.setTeamState(9);
            team.setDeleteTime(Long.parseLong(DateUtil.format(new Date(), DatePattern.PURE_DATETIME_PATTERN)));
            team.setDeleteRemark("撤销创建队伍，未创建关联");
            int i = teamMapper.updateById(team);
            return false;
        }
        teamGameCharacter.setGcId(gameCharacter.getId());
        teamGameCharacter.setCreateTime(Long.parseLong(DateUtil.format(new Date(), DatePattern.PURE_DATETIME_PATTERN)));
        teamGameCharacter.setDelState(0);
        int insert_tgc = teamGameCharacterMapper.insert(teamGameCharacter);
        if (insert_tgc != 1) {
            team.setTeamState(9);
            team.setDeleteTime(Long.parseLong(DateUtil.format(new Date(), DatePattern.PURE_DATETIME_PATTERN)));
            team.setDeleteRemark("撤销创建队伍，未创建关联");
            int i = teamMapper.updateById(team);
            return false;
        }

        return true;
    }

    @Override
    public ChangeTeam StartTeam(long groupId, long userId, String teamName) {
        ChangeTeam changeTeam = new ChangeTeam();
        changeTeam.setCode(false);
        QueryWrapper<Team> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("group_id", groupId)
                .eq("user_id", userId)
                .ne("team_state", 9);
        if (teamName != null && !teamName.isBlank()) {
            queryWrapper.eq("team_name", teamName);
        }
        List<Team> teams = teamMapper.selectList(queryWrapper);
        if (teams.isEmpty()) {
            changeTeam.setMsg("没有找到你创建的队伍");
            return changeTeam;
        }
        if (teams.size() > 1) {
            changeTeam.setMsg("你有多个队伍，请使用：开打 队伍名");
            return changeTeam;
        }
        Team team = teams.getFirst();
        team.setRemark("开打中");
        team.setModifyTime(Long.parseLong(DateUtil.format(new Date(), DatePattern.PURE_DATETIME_PATTERN)));
        int update = teamMapper.updateById(team);
        if (update <= 0) {
            changeTeam.setMsg("标记开打失败");
            return changeTeam;
        }
        changeTeam.setCode(true);
        changeTeam.setMsg("队伍「" + team.getTeamName() + "」已标记为开打中");
        return changeTeam;
    }

}
