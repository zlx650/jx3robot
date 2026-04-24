package cn.weirdsky.jx3.jjcbot.service.impl;

import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;

import cn.weirdsky.jx3.jjcbot.component.scheduler.impl.ServerMinitorScheduler;
import cn.weirdsky.jx3.jjcbot.config.JJCBotConfig;
import cn.weirdsky.jx3.jjcbot.consts.HttpStatus;
import cn.weirdsky.jx3.jjcbot.mapper.GameCharacterMapper;
import cn.weirdsky.jx3.jjcbot.pojo.GameCharacter;
import cn.weirdsky.jx3.jjcbot.service.IGameCharacterService;
import cn.weirdsky.jx3.jjcbot.to.*;
import cn.weirdsky.jx3.jjcbot.vo.GameCharacterVO;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import jakarta.annotation.Resource;
import jx3api.api.http.ApiService;
import jx3api.api.http.BaseResult;
import jx3api.api.http.data.role.attribute.RoleAttributeData;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.StringUtils;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author zhut
 * @author Kaj
 * @since 2025-05-19
 */
@Service
public class GameCharacterServiceImpl implements IGameCharacterService {

    private final static Logger logger = LoggerFactory.getLogger(GameCharacterServiceImpl.class);

    @Resource
    private ApiService apiService;

    @Resource
    private JJCBotConfig jjcBotConfig;

    @Resource
    private GameCharacterMapper gameCharacterMapper;

    public BindGC BindRole(String server, String name, long groupId, long userId) {
        if (server == null) {
            server = jjcBotConfig.defaultServer;
        }
        if (StringUtils.isEmpty(server)) {
            server = "唯我独尊";
        }
        BindGC result = new BindGC();
        result.setCode(false);
        // 无外部凭证时，降级为本地手动绑定，保障求职/组队主链路可用
        if (!canUseExternalRoleApi()) {
            return BindRoleManual(server, name, "未知", groupId, userId);
        }
        RoleAttributeData roleAttributeData = roleAttribute(server, name);
        if (roleAttributeData == null) {
            result.setMsg("角色不存在");
            return result;
        } else if (roleAttributeData.getGlobalRoleId() == null) {
            result.setMsg(roleAttributeData.getRoleName());
            result.setMsg("绑定失败，请确保你的角色近期在世界频道进行过发言");
            return result;
        }
        QueryWrapper<GameCharacter> queryWrapper1 = new QueryWrapper<>();
        queryWrapper1.eq("user_id", userId)
                .eq("group_id", groupId)
                .ne("gc_state", 9);
        List<GameCharacter> gameCharacters = gameCharacterMapper.selectList(queryWrapper1);
        if (gameCharacters.size() >= jjcBotConfig.gcLimit) {
            result.setMsg("绑定失败，你的角色绑定数量已达上限");
            return result;
        }
        QueryWrapper<GameCharacter> queryWrapper2 = new QueryWrapper<>();
        queryWrapper2.eq("uid", roleAttributeData.getRoleId())
                .eq("group_id", groupId)
                .eq("user_id", userId)
                .ne("gc_state", 9);
        List<GameCharacter> gameCharacters1 = gameCharacterMapper.selectList(queryWrapper2);
        if (!gameCharacters1.isEmpty()) {
            result.setMsg("你已绑定该角色");
            return result;
        }
        Map<String, Object> matchRecent = matchRecent(server, name);
        int mmr = 0;
        if (matchRecent.size() == 1) {
            result.setMsg((String) matchRecent.get("msg"));
            return result;
        }
        if (matchRecent.containsKey("performance")) {
            Map<String, Object> performance = (Map<String, Object>) matchRecent.get("performance");

            if (performance.containsKey("3v3")) {
                Map<String, Object> v3v3 = (Map<String, Object>) performance.get("3v3");

                if (v3v3.containsKey("mmr")) {
                    Object mmrObj = v3v3.get("mmr");
                    mmr = ((Number) mmrObj).intValue();
                }
            }
        }
        GameCharacter gameCharacter = new GameCharacter();
        gameCharacter.setCreateTime(Long.parseLong(DateUtil.format(new Date(), DatePattern.PURE_DATETIME_PATTERN)));
        gameCharacter.setGcKungfu(roleAttributeData.getKungfuName());
        gameCharacter.setGcName(roleAttributeData.getRoleName());
        gameCharacter.setScore(roleAttributeData.getPanelList().getScore());
        gameCharacter.setJjcRank(mmr);
        gameCharacter.setServerCode(server);
        gameCharacter.setGcState(0);
        gameCharacter.setDefaultGc(gameCharacters.isEmpty() ? 1 : 0);
        gameCharacter.setBindRank(gameCharacters.size() + 1);
        gameCharacter.setUid(roleAttributeData.getRoleId());
        gameCharacter.setGroupId(groupId);
        gameCharacter.setUserId(userId);
        int insert = gameCharacterMapper.insert(gameCharacter);
        if (insert <= 0) {
            result.setMsg("新绑定插入失败");
            return result;
        }
        result.setData(gameCharacter);
        result.setCode(true);
        result.setMsg("绑定成功，求职和队伍将使用默认角色，如果你有多个角色可以继续绑定，并通过<角色切换>命令切换默认角色");
        return result;
    }

    @Override
    public BindGC BindRoleManual(String server, String name, String kungfu, long groupId, long userId) {
        if (!StringUtils.hasText(server)) {
            server = jjcBotConfig.defaultServer;
        }
        if (!StringUtils.hasText(server)) {
            server = "唯我独尊";
        }
        if (!StringUtils.hasText(kungfu)) {
            kungfu = "未知";
        }
        return bindRoleByLocalFallback(server, name, kungfu, groupId, userId);
    }

    @Override
    public BindGC UpdateRoleManual(long userId, long groupId, Integer bindRank, String kungfu) {
        BindGC result = new BindGC();
        result.setCode(false);
        if (!StringUtils.hasText(kungfu)) {
            result.setMsg("心法不能为空");
            return result;
        }

        QueryWrapper<GameCharacter> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId)
                .eq("group_id", groupId)
                .ne("gc_state", 9);
        if (bindRank == null) {
            queryWrapper.eq("default_gc", 1);
        } else {
            queryWrapper.eq("bind_rank", bindRank);
        }
        GameCharacter gameCharacter = gameCharacterMapper.selectOne(queryWrapper);
        if (gameCharacter == null) {
            result.setMsg(bindRank == null ? "未找到默认角色，请先绑定角色或使用角色切换" : "未找到该序号角色");
            return result;
        }

        gameCharacter.setGcKungfu(kungfu);
        gameCharacter.setModifyTime(Long.parseLong(DateUtil.format(new Date(), DatePattern.PURE_DATETIME_PATTERN)));
        int update = gameCharacterMapper.updateById(gameCharacter);
        if (update <= 0) {
            result.setMsg("修改角色信息失败");
            return result;
        }
        result.setCode(true);
        result.setData(gameCharacter);
        result.setMsg("修改成功：" + gameCharacter.getGcName() + "（心法：" + kungfu + "）");
        return result;
    }

    public UnBindGC UnBindRole(long userId, long groupId, int bindRank) {
        UnBindGC unBindGC = new UnBindGC();
        unBindGC.setCode(false);
        QueryWrapper<GameCharacter> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId)
                .eq("group_id", groupId)
                .eq("bind_rank", bindRank)
                .ne("gc_state", 9);
        GameCharacter gameCharacter = gameCharacterMapper.selectOne(queryWrapper);
        if (gameCharacter == null) {
            return unBindGC;
        }
        QueryWrapper<GameCharacter> queryWrapper1 = new QueryWrapper<>();
        queryWrapper1.eq("user_id", userId)
                .eq("group_id", groupId)
                .ne("id", gameCharacter.getId())
                .ne("gc_state", 9);
        List<GameCharacter> gameCharacters = gameCharacterMapper.selectList(queryWrapper1);
        if (gameCharacter.getDefaultGc() == 1) {
            if (!gameCharacters.isEmpty()) {
                GameCharacter gameCharacter1 = gameCharacters.getFirst();
                gameCharacter1.setDefaultGc(1);
                int i = gameCharacterMapper.updateById(gameCharacter1);
                if (i <= 0) {
                    unBindGC.setMsg("解绑角色失败");
                    return unBindGC;
                }

            }
            gameCharacter.setDefaultGc(0);
        }
        gameCharacter.setGcState(9);
        gameCharacter.setBindRank(0);
        gameCharacter.setModifyTime(Long.parseLong(DateUtil.format(new Date(), DatePattern.PURE_DATETIME_PATTERN)));
        gameCharacter.setDeleteTime(Long.parseLong(DateUtil.format(new Date(), DatePattern.PURE_DATETIME_PATTERN)));
        gameCharacter.setDeleteRemark("用户手动解绑");
        int update = gameCharacterMapper.updateById(gameCharacter);
        if (update <= 0) {
            unBindGC.setMsg("解绑角色失败");
            return unBindGC;
        }
        boolean b = reBindRank(userId, groupId);
        if (!b) {
            unBindGC.setMsg("重新排序角色失败");
            return unBindGC;
        }
        unBindGC.setCode(true);
        unBindGC.setMsg("解绑 " + gameCharacter.getGcName() + " 角色成功");
        return unBindGC;
    }

    @Override
    public SetDefaultGC SetDefaultRole(long userId, long groupId, int bind_rank) {
        SetDefaultGC setDefaultGC = new SetDefaultGC();
        setDefaultGC.setCode(false);
        QueryWrapper<GameCharacter> queryWrapper1 = new QueryWrapper<>();
        queryWrapper1.eq("user_id", userId)
                .eq("group_id", groupId)
                .eq("default_gc", 1)
                .ne("gc_state", 9);
        GameCharacter gameCharacter_old = gameCharacterMapper.selectOne(queryWrapper1);
        QueryWrapper<GameCharacter> queryWrapper2 = new QueryWrapper<>();
        queryWrapper2.eq("user_id", userId)
                .eq("group_id", groupId)
                .eq("bind_rank", bind_rank)
                .ne("gc_state", 9);
        GameCharacter gameCharacter_new = gameCharacterMapper.selectOne(queryWrapper2);
        if (gameCharacter_old == null || gameCharacter_new == null) {
            setDefaultGC.setMsg("角色切换失败");
            return setDefaultGC;
        }

        gameCharacter_old.setDefaultGc(0);
        gameCharacter_old.setModifyTime(Long.parseLong(DateUtil.format(new Date(), DatePattern.PURE_DATETIME_PATTERN)));
        int update = gameCharacterMapper.updateById(gameCharacter_old);
        if (update <= 0) {
            setDefaultGC.setMsg("角色切换失败");
            return setDefaultGC;
        }
        gameCharacter_new.setDefaultGc(1);
        gameCharacter_new.setModifyTime(Long.parseLong(DateUtil.format(new Date(), DatePattern.PURE_DATETIME_PATTERN)));
        update = gameCharacterMapper.updateById(gameCharacter_new);
        if (update <= 0) {
            setDefaultGC.setMsg("角色切换失败");
            return setDefaultGC;
        }
        setDefaultGC.setMsg("角色成功切换为：" + gameCharacter_new.getGcName());
        setDefaultGC.setCode(true);
        return setDefaultGC;
    }

    @Override
    public GetGameCharacter GetRoleList(long userId, long groupId) {
        GetGameCharacter getGameCharacter = new GetGameCharacter();
        QueryWrapper<GameCharacter> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId)
                .eq("group_id", groupId)
                .ne("gc_state", 9)
                .orderByAsc("bind_rank");
        List<GameCharacter> gameCharacters = gameCharacterMapper.selectList(queryWrapper);
        List<GameCharacterVO> gameCharacterVOs = gameCharacters.stream().map(GameCharacterVO::new).toList();
        getGameCharacter.setCode(true);
        getGameCharacter.setData(gameCharacterVOs);
        return getGameCharacter;
    }

    @Override
    public RefreshGC RefreshGameCharacterByGroup(long groupId) {
        RefreshGC refreshGC = new RefreshGC();
        if (!canUseExternalRoleApi()) {
            refreshGC.setCode(true);
            refreshGC.setMsg("未配置外部凭证，已跳过角色外部数据刷新");
            return refreshGC;
        }
        refreshGC.setCode(false);
        QueryWrapper<GameCharacter> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("group_id", groupId)
                .eq("gc_state", 1)
                .or()
                .eq("gc_state", 0)
                .orderByAsc("bind_rank");
        List<GameCharacter> gameCharacters = gameCharacterMapper.selectList(queryWrapper);
        int c = 0;
        for (GameCharacter gameCharacter : gameCharacters) {
            RoleAttributeData roleAttributeData = roleAttribute(gameCharacter.getServerCode(), gameCharacter.getGcName());
            if (roleAttributeData == null) {
//                gameCharacter.setGcState(9);
//                gameCharacter.setDeleteTime(Long.parseLong(DateUtil.format(new Date(), DatePattern.PURE_DATETIME_PATTERN)));
//                gameCharacter.setDeleteRemark("角色刷新时未查询到");
//                int insert = gameCharacterMapper.insert(gameCharacter);
                logger.error("角色刷新时未查询到" + gameCharacter.getGcName() + "角色信息:" + gameCharacter.getId());
            }  else if (roleAttributeData.getGlobalRoleId() == null) {
                refreshGC.setMsg(roleAttributeData.getRoleName());
                return refreshGC;
            } else {
                Map<String, Object> matchRecent = matchRecent(gameCharacter.getServerCode(), gameCharacter.getGcName());
                int mmr = 0;
                if (matchRecent.size() == 1) {
                    refreshGC.setMsg((String) matchRecent.get("msg"));
                    return refreshGC;
                }
                if (matchRecent.containsKey("performance")) {
                    Map<String, Object> performance = (Map<String, Object>) matchRecent.get("performance");

                    if (performance.containsKey("3v3")) {
                        Map<String, Object> v3v3 = (Map<String, Object>) performance.get("3v3");

                        if (v3v3.containsKey("mmr")) {
                            Object mmrObj = v3v3.get("mmr");
                            mmr = ((Number) mmrObj).intValue();
                        }
                    }
                }
                gameCharacter.setModifyTime(Long.parseLong(DateUtil.format(new Date(), DatePattern.PURE_DATETIME_PATTERN)));
                gameCharacter.setScore(roleAttributeData.getPanelList().getScore());
                gameCharacter.setJjcRank(mmr);
                gameCharacter.setScore(roleAttributeData.getPanelList().getScore());
                gameCharacter.setGcState(1);
                int update = gameCharacterMapper.updateById(gameCharacter);
                c += update;
                if (update <= 0) {
                    logger.error("角色刷新时更新失败" + gameCharacter.getGcName() + "角色信息:" + gameCharacter.getId());
                }
            }
        }
        refreshGC.setCode(true);
        refreshGC.setMsg("共" + gameCharacters.size() + "个角色，其中" + c + "个角色刷新成功");
        return refreshGC;
    }

    @Override
    public RefreshGC RefreshGameCharacter() {
        RefreshGC refreshGC = new RefreshGC();
        if (!canUseExternalRoleApi()) {
            refreshGC.setCode(true);
            refreshGC.setMsg("未配置外部凭证，已跳过角色外部数据刷新");
            return refreshGC;
        }
        refreshGC.setCode(false);
        QueryWrapper<GameCharacter> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("gc_state", 1)
                .or()
                .eq("gc_state", 0)
                .orderByAsc("bind_rank");
        List<GameCharacter> gameCharacters = gameCharacterMapper.selectList(queryWrapper);
        int c = 0;
        for (GameCharacter gameCharacter : gameCharacters) {
            RoleAttributeData roleAttributeData = roleAttribute(gameCharacter.getServerCode(), gameCharacter.getGcName());
            if (roleAttributeData == null) {
//                gameCharacter.setGcState(9);
//                gameCharacter.setDeleteTime(Long.parseLong(DateUtil.format(new Date(), DatePattern.PURE_DATETIME_PATTERN)));
//                gameCharacter.setDeleteRemark("角色刷新时未查询到");
//                int insert = gameCharacterMapper.insert(gameCharacter);
                logger.error("角色刷新时未查询到" + gameCharacter.getGcName() + "角色信息:" + gameCharacter.getId());
            }  else if (roleAttributeData.getGlobalRoleId() == null) {
                refreshGC.setMsg(roleAttributeData.getRoleName());
                return refreshGC;
            } else {
                Map<String, Object> matchRecent = matchRecent(gameCharacter.getServerCode(), gameCharacter.getGcName());
                if (matchRecent.size() == 1) {
                    refreshGC.setMsg((String) matchRecent.get("msg"));
                    return refreshGC;
                }
                int mmr = 0;
                if (matchRecent.containsKey("performance")) {
                    Map<String, Object> performance = (Map<String, Object>) matchRecent.get("performance");

                    if (performance.containsKey("3v3")) {
                        Map<String, Object> v3v3 = (Map<String, Object>) performance.get("3v3");

                        if (v3v3.containsKey("mmr")) {
                            Object mmrObj = v3v3.get("mmr");
                            mmr = ((Number) mmrObj).intValue();
                        }
                    }
                }
                gameCharacter.setModifyTime(Long.parseLong(DateUtil.format(new Date(), DatePattern.PURE_DATETIME_PATTERN)));
                gameCharacter.setScore(roleAttributeData.getPanelList().getScore());
                gameCharacter.setJjcRank(mmr);
                gameCharacter.setScore(roleAttributeData.getPanelList().getScore());
                gameCharacter.setGcState(1);
                int update = gameCharacterMapper.updateById(gameCharacter);
                c += update;
                if (update <= 0) {
                    logger.error("角色刷新时更新失败" + gameCharacter.getGcName() + "角色信息:" + gameCharacter.getId());
                }
            }
        }
        refreshGC.setCode(true);
        refreshGC.setMsg("共" + gameCharacters.size() + "个角色，其中" + c + "个角色刷新成功");
        return refreshGC;
    }

    @Override
    public GetGameCharacter GetRoleByUser(long userId, long groupId) {
        GetGameCharacter getGameCharacter = new GetGameCharacter();
        getGameCharacter.setCode(false);
        QueryWrapper<GameCharacter> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId)
                .eq("group_id", groupId)
                .ne("gc_state", 9)
                .eq("default_gc", 1);
        List<GameCharacter> gameCharacters = gameCharacterMapper.selectList(queryWrapper);
        if (gameCharacters.size() == 1) {
            getGameCharacter.setCode(true);
            List<GameCharacterVO> gameCharacterVOs = gameCharacters.stream().map(GameCharacterVO::new).toList();
            getGameCharacter.setData(gameCharacterVOs);
            getGameCharacter.setMsg("获取成功");
        }
        return getGameCharacter;
    }

    @Override
    public BindGC UpdateRoleProfileByName(long userId, long groupId, String roleName, String kungfu, Integer jjcRank) {
        BindGC result = new BindGC();
        result.setCode(false);
        if (!StringUtils.hasText(roleName)) {
            result.setMsg("角色名不能为空");
            return result;
        }
        if (!StringUtils.hasText(kungfu)) {
            result.setMsg("心法不能为空");
            return result;
        }
        if (jjcRank == null || jjcRank < 0) {
            result.setMsg("JJC分数格式不正确");
            return result;
        }

        QueryWrapper<GameCharacter> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId)
                .eq("group_id", groupId)
                .eq("gc_name", roleName)
                .ne("gc_state", 9)
                .orderByAsc("bind_rank");
        List<GameCharacter> gameCharacters = gameCharacterMapper.selectList(queryWrapper);
        GameCharacter gameCharacter;
        if (gameCharacters.isEmpty()) {
            // 角色不存在则直接本地创建并设为默认，确保“玩家信息”命令开箱可用
            QueryWrapper<GameCharacter> allUserRoles = new QueryWrapper<>();
            allUserRoles.eq("user_id", userId)
                    .eq("group_id", groupId)
                    .ne("gc_state", 9);
            List<GameCharacter> roles = gameCharacterMapper.selectList(allUserRoles);
            gameCharacter = new GameCharacter();
            gameCharacter.setCreateTime(Long.parseLong(DateUtil.format(new Date(), DatePattern.PURE_DATETIME_PATTERN)));
            gameCharacter.setGcKungfu(kungfu);
            gameCharacter.setGcName(roleName);
            gameCharacter.setScore(0);
            gameCharacter.setJjcRank(jjcRank);
            gameCharacter.setServerCode(jjcBotConfig.defaultServer == null || jjcBotConfig.defaultServer.isBlank() ? "唯我独尊" : jjcBotConfig.defaultServer);
            gameCharacter.setGcState(0);
            gameCharacter.setDefaultGc(roles.isEmpty() ? 1 : 0);
            gameCharacter.setBindRank(roles.size() + 1);
            gameCharacter.setUid("local:" + groupId + ":" + userId + ":" + roleName);
            gameCharacter.setGroupId(groupId);
            gameCharacter.setUserId(userId);
            int insert = gameCharacterMapper.insert(gameCharacter);
            if (insert <= 0) {
                result.setMsg("玩家信息更新失败");
                return result;
            }
        } else {
            gameCharacter = gameCharacters.getFirst();
            gameCharacter.setGcKungfu(kungfu);
            gameCharacter.setJjcRank(jjcRank);
            gameCharacter.setModifyTime(Long.parseLong(DateUtil.format(new Date(), DatePattern.PURE_DATETIME_PATTERN)));
            int update = gameCharacterMapper.updateById(gameCharacter);
            if (update <= 0) {
                result.setMsg("玩家信息更新失败");
                return result;
            }
        }

        result.setCode(true);
        result.setData(gameCharacter);
        result.setMsg("玩家信息已更新：" + gameCharacter.getGcName() + "（JJC：" + jjcRank + "，心法：" + kungfu + "）");
        return result;
    }

    private RoleAttributeData roleAttribute(String server, String name) {
        RoleAttributeData roleAttributeData = null;
        BaseResult<RoleAttributeData> baseResult = apiService.roleAttribute(server, name, jjcBotConfig.ticket);
        if (baseResult.getCode() == HttpStatus.SUCCESS) {
            roleAttributeData = baseResult.getData();
        } else {
            roleAttributeData = new RoleAttributeData();
            roleAttributeData.setRoleName(baseResult.getMsg());
        }
        return roleAttributeData;
    }

    private Map<String, Object> matchRecent(String server, String name) {
        Map<String, Object> matchRecent = null;
        BaseResult<Map<String, Object>> baseResult = apiService.matchRecent(server, name, 33, jjcBotConfig.ticket);
        if (baseResult.getCode() == HttpStatus.SUCCESS) {
            matchRecent = baseResult.getData();
        } else {
            matchRecent = new HashMap<>();
            matchRecent.put("msg", baseResult.getMsg());
        }
        return matchRecent;
    }

    private boolean reBindRank(long userId, long groupId) {
        QueryWrapper<GameCharacter> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId)
                .eq("group_id", groupId)
                .ne("gc_state", 9);
        List<GameCharacter> gameCharacters = gameCharacterMapper.selectList(queryWrapper);
        for (int i = 0; i < gameCharacters.size(); i++) {
            GameCharacter character = gameCharacters.get(i);
            character.setBindRank(i + 1); // 设置排序字段为 1 到 n
            character.setModifyTime(Long.parseLong(DateUtil.format(new Date(), DatePattern.PURE_DATETIME_PATTERN)));
            int i1 = gameCharacterMapper.updateById(character);// 按主键更新
            if (i1 <= 0) {
                return false;
            }
        }
        return true;
    }

    private boolean canUseExternalRoleApi() {
        return StringUtils.hasText(jjcBotConfig.token) && StringUtils.hasText(jjcBotConfig.ticket);
    }

    private BindGC bindRoleByLocalFallback(String server, String name, String kungfu, long groupId, long userId) {
        BindGC result = new BindGC();
        result.setCode(false);

        if (!StringUtils.hasText(name)) {
            result.setMsg("角色名不能为空");
            return result;
        }

        QueryWrapper<GameCharacter> userRolesQuery = new QueryWrapper<>();
        userRolesQuery.eq("user_id", userId)
                .eq("group_id", groupId)
                .ne("gc_state", 9);
        List<GameCharacter> gameCharacters = gameCharacterMapper.selectList(userRolesQuery);
        if (gameCharacters.size() >= jjcBotConfig.gcLimit) {
            result.setMsg("绑定失败，你的角色绑定数量已达上限");
            return result;
        }

        QueryWrapper<GameCharacter> duplicateQuery = new QueryWrapper<>();
        duplicateQuery.eq("group_id", groupId)
                .eq("user_id", userId)
                .eq("gc_name", name)
                .eq("server_code", server)
                .ne("gc_state", 9);
        if (!gameCharacterMapper.selectList(duplicateQuery).isEmpty()) {
            result.setMsg("你已绑定该角色");
            return result;
        }

        GameCharacter gameCharacter = new GameCharacter();
        gameCharacter.setCreateTime(Long.parseLong(DateUtil.format(new Date(), DatePattern.PURE_DATETIME_PATTERN)));
        gameCharacter.setGcKungfu(kungfu);
        gameCharacter.setGcName(name);
        gameCharacter.setScore(0);
        gameCharacter.setJjcRank(0);
        gameCharacter.setServerCode(server);
        gameCharacter.setGcState(0);
        gameCharacter.setDefaultGc(gameCharacters.isEmpty() ? 1 : 0);
        gameCharacter.setBindRank(gameCharacters.size() + 1);
        gameCharacter.setUid("local:" + groupId + ":" + userId + ":" + name);
        gameCharacter.setGroupId(groupId);
        gameCharacter.setUserId(userId);
        int insert = gameCharacterMapper.insert(gameCharacter);
        if (insert <= 0) {
            result.setMsg("新绑定插入失败");
            return result;
        }
        result.setData(gameCharacter);
        result.setCode(true);
        result.setMsg("本地模式绑定成功（心法：" + kungfu + "），可继续使用求职/组队功能");
        return result;
    }
}
