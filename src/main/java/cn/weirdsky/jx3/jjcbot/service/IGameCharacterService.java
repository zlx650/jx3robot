package cn.weirdsky.jx3.jjcbot.service;

import cn.weirdsky.jx3.jjcbot.to.*;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author zhut
 * @author Kaj
 * @since 2025-05-19
 */
public interface IGameCharacterService {

    BindGC BindRole(String server, String name, long groupId, long userId);
    BindGC BindRoleManual(String server, String name, String kungfu, long groupId, long userId);
    BindGC UpdateRoleManual(long userId, long groupId, Integer bindRank, String kungfu);

    UnBindGC UnBindRole(long userId, long groupId, int bindRank);

    SetDefaultGC SetDefaultRole(long userId, long groupId, int bind_rank);

    GetGameCharacter GetRoleList(long userId , long groupId);

    RefreshGC RefreshGameCharacterByGroup(long groupId);

    RefreshGC RefreshGameCharacter();

    GetGameCharacter GetRoleByUser(long userId, long groupId);

    /**
     * 玩家信息命令：根据角色名更新默认角色的基础数据（不依赖外部接口）
     */
    BindGC UpdateRoleProfileByName(long userId, long groupId, String roleName, String kungfu, Integer jjcRank);
}
