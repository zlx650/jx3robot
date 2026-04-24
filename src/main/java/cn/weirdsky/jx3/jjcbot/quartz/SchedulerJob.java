package cn.weirdsky.jx3.jjcbot.quartz;

import cn.weirdsky.jx3.jjcbot.pojo.SysScheduler;
import cn.weirdsky.jx3.jjcbot.service.ISchedulerService;
import jakarta.annotation.Resource;
import org.quartz.*;
import org.springframework.stereotype.Component;

@Component
public class SchedulerJob implements Job {

    @Resource
    private ISchedulerService schedulerService;

    @Override
    public void execute(JobExecutionContext jobExecutionContext) throws JobExecutionException {
        JobDataMap dataMap = jobExecutionContext.getMergedJobDataMap();
        SysScheduler task = (SysScheduler) dataMap.get("task");
        schedulerService.executeTask(task);
    }
}