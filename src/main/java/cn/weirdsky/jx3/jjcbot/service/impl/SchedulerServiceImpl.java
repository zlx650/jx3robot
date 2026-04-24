package cn.weirdsky.jx3.jjcbot.service.impl;

import cn.weirdsky.jx3.jjcbot.component.scheduler.IScheduler;
import cn.weirdsky.jx3.jjcbot.mapper.SchedulerMapper;
import cn.weirdsky.jx3.jjcbot.pojo.SysScheduler;
import cn.weirdsky.jx3.jjcbot.service.ISchedulerService;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import jakarta.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author Kaj
 * @since 2025-10-15
 */
@Service
public class SchedulerServiceImpl implements ISchedulerService {

    private static final Logger logger = LoggerFactory.getLogger(SchedulerServiceImpl.class);

    private final Map<String, IScheduler> schedulers = new HashMap<>();
    private final Set<String> runningTasks = ConcurrentHashMap.newKeySet();

    @Resource
    private SchedulerMapper schedulerMapper;

    @Autowired
    public SchedulerServiceImpl(List<IScheduler> schedulerList) {
        for (IScheduler scheduler : schedulerList) {
            schedulers.put(scheduler.getComponentName(), scheduler);
        }
    }

    @Override
    public List<SysScheduler> getActiveTasks(Integer type) {
        QueryWrapper<SysScheduler> query = new QueryWrapper<>();
        query.eq("task_state", 1)
                .eq("task_type", type)
                .eq("del_state", 0);
        return schedulerMapper.selectList(query);
    }

    @Override
    public void executeTask(SysScheduler task) {
        IScheduler scheduler = schedulers.get(task.getComponentName());
        if (scheduler == null) {
            logger.warn("❌ 未找到任务组件 [{}]", task.getComponentName());
            return;
        }
        scheduler.executeTask(task);
    }

}
