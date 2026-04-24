package cn.weirdsky.jx3.jjcbot.service.impl;

import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import cn.weirdsky.jx3.jjcbot.dto.ApplicationDTO;
import cn.weirdsky.jx3.jjcbot.mapper.ApplicationMapper;
import cn.weirdsky.jx3.jjcbot.mapper.GameCharacterMapper;
import cn.weirdsky.jx3.jjcbot.pojo.Application;
import cn.weirdsky.jx3.jjcbot.pojo.GameCharacter;
import cn.weirdsky.jx3.jjcbot.service.IApplicationService;
import cn.weirdsky.jx3.jjcbot.to.*;
import cn.weirdsky.jx3.jjcbot.vo.ApplicationVO;
import cn.weirdsky.jx3.jjcbot.vo.RecommendVO;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import jakarta.annotation.Resource;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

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
public class ApplicationServiceImpl implements IApplicationService {

    @Resource
    private GameCharacterMapper gameCharacterMapper;
    @Resource
    private ApplicationMapper applicationMapper;

    public JoinApplcation JoinApplicationList(long groupId, long userId, int mode, String desc) {
        return JoinApplicationCommon(groupId, userId, mode, desc, null);
    }

    @Override
    public JoinApplcation JoinApplicationList(long groupId, long userId, int mode, String desc, String displayName) {
        return JoinApplicationCommon(groupId, userId, mode, desc, displayName);
    }

    public JoinApplcation JoinApplicationList(long groupId, long userId, String desc) {
        int mode = 33;
        return JoinApplicationCommon(groupId, userId, mode, desc, null);
    }

    @Override
    public JoinApplcation JoinApplicationList(long groupId, long userId, String desc, String displayName) {
        int mode = 33;
        return JoinApplicationCommon(groupId, userId, mode, desc, displayName);
    }

    @Override
    public LeaveApplication LeaveApplicationList(long groupId, long userId) {
        LeaveApplication leaveApplication = new LeaveApplication();
        leaveApplication.setCode(false);
        QueryWrapper<Application> objectQueryWrapper = new QueryWrapper<>();
        objectQueryWrapper.eq("group_id", groupId)
                .eq("user_id", userId)
                .ne("application_state", 9);
        List<Application> applications = applicationMapper.selectList(objectQueryWrapper);
        if (applications.size() != 1) {
            leaveApplication.setMsg("没有找到该用户在队列中");
        } else {
            Application application = applications.getFirst();
            application.setApplicationState(9);
            application.setDeleteTime(Long.parseLong(DateUtil.format(new Date(), DatePattern.PURE_DATETIME_PATTERN)));
            application.setDeleteRemark("用户主动取消");
            int i = applicationMapper.updateById(application);
            leaveApplication.setCode(i > 0);
            if (leaveApplication.isCode()) {
                leaveApplication.setMsg("取消求职成功");
            } else {
                leaveApplication.setMsg("取消求职失败");
            }
        }
        return leaveApplication;
    }

    @Override
    public LeaveApplication FinishApplicationList(long groupId, long userId) {
        LeaveApplication leaveApplication = LeaveApplicationList(groupId, userId);
        if (leaveApplication != null && leaveApplication.isCode()) {
            leaveApplication.setMsg("求职已标记成功，已从求职列表移除");
        } else if (leaveApplication != null && (leaveApplication.getMsg() == null || leaveApplication.getMsg().isBlank())) {
            leaveApplication.setMsg("未找到可结束的求职信息");
        }
        return leaveApplication;
    }

    @Override
    public GetApplicationList GetApplicationListByGroup(long groupId) {
        GetApplicationList getApplicationList = new GetApplicationList();
        QueryWrapper<Application> objectQueryWrapper = new QueryWrapper<>();
        objectQueryWrapper.eq("group_id", groupId)
                .ne("application_state", 9)
                .orderByDesc("create_time");
        List<Application> applications = applicationMapper.selectList(objectQueryWrapper);
        if (!applications.isEmpty()) {
            List<ApplicationVO> applicationVOList = getList(applications);
            getApplicationList.setCode(true);
            getApplicationList.setData(applicationVOList);
            getApplicationList.setMsg("获取成功");
        }
        return getApplicationList;
    }

    @Override
    public GetApplicationList GetApplicationListByGroup(long groupId, int applicationMode) {
        GetApplicationList getApplicationList = new GetApplicationList();
        QueryWrapper<Application> objectQueryWrapper = new QueryWrapper<>();
        objectQueryWrapper.eq("group_id", groupId)
                .eq("application_mode", applicationMode)
                .ne("application_state", 9)
                .orderByDesc("create_time");
        List<Application> applications = applicationMapper.selectList(objectQueryWrapper);
        if (!applications.isEmpty()) {
            List<ApplicationVO> applicationVOList = getList(applications);
            getApplicationList.setCode(true);
            getApplicationList.setData(applicationVOList);
            getApplicationList.setMsg("获取成功");
        }
        return getApplicationList;
    }

    @Override
    public RecommendList GetRecommendListBySchool(long groupId, String school) {
        RecommendList recommendList = new RecommendList();
        recommendList.setCode(false);
        List<ApplicationDTO> applicationsBySchool = applicationMapper.findApplicationsBySchool(school, groupId);
        List<RecommendVO> recommendListConvert = applicationsBySchool.stream().map(dto -> {
            RecommendVO vo = new RecommendVO();
            BeanUtils.copyProperties(dto, vo);
            return vo;
        }).collect(Collectors.toList());
        if (recommendListConvert.isEmpty()) {
            recommendList.setMsg("没有检测到需求");
            return recommendList;
        }
        recommendList.setCode(true);
        recommendList.setData(recommendListConvert);
        recommendList.setMsg("检测到需求，现具有以下推荐：\n");
        return recommendList;
    }

    @Override
    public RecommendApp GetRecommendApplication(long groupId, int id) {
        RecommendApp recommendApp = new RecommendApp();
        recommendApp.setCode(false);
        QueryWrapper<Application> objectQueryWrapper = new QueryWrapper<>();
        objectQueryWrapper.eq("group_id", groupId)
                .eq("id", id)
                .ne("application_state", 9);
        Application application = applicationMapper.selectOne(objectQueryWrapper);
        if (application == null) {
            recommendApp.setMsg("没有找到该用户");
            return recommendApp;
        }
        recommendApp.setCode(true);
        recommendApp.setData(application.getUserId());
        recommendApp.setMsg("为您@该成员\n您有新的BOSS直聘消息！");
        return recommendApp;
    }


    private JoinApplcation JoinApplicationCommon(long groupId, long userId, int mode, String desc, String displayName) {
        JoinApplcation joinApplcation = new JoinApplcation();
        joinApplcation.setCode(false);
        QueryWrapper<GameCharacter> queryWrapper1 = new QueryWrapper<>();
        queryWrapper1.eq("user_id", userId)
                .eq("group_id", groupId)
                .eq("default_gc", 1)
                .ne("gc_state", 9);
        GameCharacter gameCharacter = gameCharacterMapper.selectOne(queryWrapper1);
        if (gameCharacter == null) {
            joinApplcation.setMsg("请先绑定角色并设置默认角色后再求职，可用：角色绑定 角色名 心法");
            return joinApplcation;
        }

        QueryWrapper<Application> queryWrapper2 = new QueryWrapper<>();
        queryWrapper2.eq("group_id", groupId)
                .eq("user_id", userId)
                .ne("application_state", 9);
        Application application = applicationMapper.selectOne(queryWrapper2);
        if (application != null) {
            application.setApplicationState(9);
            application.setDeleteTime(Long.parseLong(DateUtil.format(new Date(), DatePattern.PURE_DATETIME_PATTERN)));
            application.setDeleteRemark("新的求职顶替");
            int i = applicationMapper.updateById(application);
            if (i <= 0) {
                joinApplcation.setMsg("更新旧求职失败");
                return joinApplcation;
            }
        }
        Application application_new = new Application();
        application_new.setApplicationMode(mode);
        application_new.setApplicationDesc(desc);
        application_new.setGroupId(groupId);
        application_new.setUserId(userId);
        application_new.setGcId(gameCharacter.getId());
        application_new.setApplicationState(1);
        application_new.setServerCode(gameCharacter.getServerCode());
        if (displayName != null && !displayName.isBlank()) {
            application_new.setRemark(displayName);
        }
        application_new.setCreateTime(Long.parseLong(DateUtil.format(new Date(), DatePattern.PURE_DATETIME_PATTERN)));

        int insert = applicationMapper.insert(application_new);
        joinApplcation.setCode(insert > 0);
        if (!joinApplcation.isCode()) {
            joinApplcation.setMsg("添加失败");
        }
        joinApplcation.setMsg("成功加入求职列表");
        return joinApplcation;
    }

    private List<ApplicationVO> getList(List<Application> applications) {
        List<Integer> gcIds = applications.stream()
                .map(Application::getGcId)
                .toList();
        // 一次性批量查询角色信息
        List<GameCharacter> gameCharacters = gameCharacterMapper.selectBatchIds(gcIds);
        List<ApplicationVO> applicationVOList;
        applicationVOList = applications.stream()
                .map(app -> {
                    GameCharacter character = gameCharacters.stream()
                            .filter(gc -> gc.getId() == app.getGcId())
                            .findFirst()
                            .orElse(null);

                    ApplicationVO vo = new ApplicationVO(app);

                    if (character != null) {
                        vo.setScore(character.getScore());
                        vo.setGcKungfu(character.getGcKungfu());
                        vo.setGcName(character.getGcName());
                        vo.setJjcRank(character.getJjcRank());
                    } else {
                        vo.setGcName("未知角色");
                    }
                    if (app.getRemark() != null && !app.getRemark().isBlank()) {
                        vo.setDisplayName(app.getRemark());
                    } else {
                        vo.setDisplayName(String.valueOf(app.getUserId()));
                    }
                    return vo;
                })
                .toList();

        return applicationVOList;
    }

}
