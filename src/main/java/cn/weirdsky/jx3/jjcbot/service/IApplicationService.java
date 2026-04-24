package cn.weirdsky.jx3.jjcbot.service;

import cn.weirdsky.jx3.jjcbot.pojo.Application;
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
public interface IApplicationService {

    JoinApplcation JoinApplicationList(long groupId, long userId, String desc);
    JoinApplcation JoinApplicationList(long groupId, long userId, String desc, String displayName);

    /**
     * 求职（mode + desc），支持描述包含空格
     */
    JoinApplcation JoinApplicationList(long groupId, long userId, int mode, String desc);
    JoinApplcation JoinApplicationList(long groupId, long userId, int mode, String desc, String displayName);

    LeaveApplication LeaveApplicationList(long groupId, long userId);

    /**
     * 求职成功：与取消求职逻辑类似，但文案不同
     */
    LeaveApplication FinishApplicationList(long groupId, long userId);

    GetApplicationList GetApplicationListByGroup(long groupId);

    GetApplicationList GetApplicationListByGroup(long groupId, int applicationMode);

    RecommendList GetRecommendListBySchool(long groupId, String school);

    RecommendApp GetRecommendApplication(long groupId, int id);

}
