package cn.weirdsky.jx3.jjcbot.service;

import cn.weirdsky.jx3.jjcbot.pojo.Team;
import cn.weirdsky.jx3.jjcbot.to.*;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author zhut
 * @author Kaj
 * @since 2025-05-19
 */
public interface ITeamService {

    CreateTeam  CreateTeam2Group(long groupId, long userId, int mode, String teamName,  String desc, String gcName, String server, int teamClient);

    CreateTeam  CreateTeam2Group(long groupId, long userId, int mode, String teamName,  String desc, String gcName, String server);

    CreateTeam  CreateTeam2Group(long groupId, long userId, int mode, String teamName,  String desc, int teamClient);

    CreateTeam  CreateTeam2Group(long groupId, long userId, int mode, String teamName,  String desc);

    CreateTeam  CreateTeam2Group(long groupId, long userId, int mode, String desc, int teamClient);

    CreateTeam  CreateTeam2Group(long groupId, long userId, int mode, String desc);

    CreateTeam CreateTeam2Group(long groupId, long userId, String desc);

    ChangeTeam ChangeTeamByName(long groupId, long userId, String teamName, String desc);

    TeamList GetTeamListNoMode(long groupId);

    TeamList GetTeamListWithMode(long groupId, int mode);

    JoinTeam JoinTeamByName(long groupId, long userId, String teamName);

    DelMember DelMemberFromTeam(long groupId, long userId, String gcName);

    DelMember DelMemberFromTeam(long groupId, long userId, String teamName, String gcName);

    HoldSpot HoldSpot2Team(long groupId, long userId, String gcName);

    HoldSpot HoldSpot2Team(long groupId, long userId, String teamName, String gcName);

    DeleteTeam DeleteTeamByName(long groupId, long userId, String teamName);

    DeleteTeam DeleteTeamNoArg(long groupId);

    DeleteTeam DeleteAllTeam();

    LeaveTeam LeaveTeamByName(long groupId, long userId, String teamName);

    /**
     * 队长标记队伍为开打状态
     */
    ChangeTeam StartTeam(long groupId, long userId, String teamName);

}
