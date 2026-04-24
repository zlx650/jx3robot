package cn.weirdsky.jx3.jjcbot.service;

import cn.weirdsky.jx3.jjcbot.pojo.SysScheduler;

import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author Kaj
 * @since 2025-05-19
 */
public interface ISchedulerService {

    /** 查询所有启用状态的任务 */
    List<SysScheduler> getActiveTasks(Integer type);

    void executeTask(SysScheduler task);

}
