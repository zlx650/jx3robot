package cn.weirdsky.jx3.jjcbot.component;

import cn.weirdsky.jx3.jjcbot.cached.SchedulerCached;
import cn.weirdsky.jx3.jjcbot.pojo.SysScheduler;
import cn.weirdsky.jx3.jjcbot.quartz.SchedulerJob;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import org.quartz.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class DynamicScheduler {

    private static final Logger logger = LoggerFactory.getLogger(DynamicScheduler.class);
    private static final Integer SCHEDULER_TYPE = 1;
    private static final Integer SCHEDULER_TEMP_TYPE = 2;

    @Resource
    private Scheduler quartzScheduler;
    @Resource
    private SchedulerCached schedulerCached;

    @Scheduled(fixedRate = 3600000)
    public void maintainTask() {
        logger.info("🔄 正在同步数据库/Redis中的定时任务配置...");
        List<SysScheduler> tasks = schedulerCached.getAllScheduler(SCHEDULER_TYPE);
        logger.info("🔄 正在同步数据库/Redis中的临时任务配置...");
        List<SysScheduler> temp_tasks = schedulerCached.getAllScheduler(SCHEDULER_TEMP_TYPE);
        logger.info("正在注册定时任务...");
        for (SysScheduler task : tasks) {
            try {
                addOrUpdateTask(task);
            } catch (SchedulerException e) {
                logger.error("定时任务 [{}] 注册失败", task.getTaskName(), e);
            }
        }
        for (SysScheduler task : temp_tasks) {
            try {
                addOrUpdateTask(task);
            } catch (SchedulerException e) {
                logger.error("临时定时任务 [{}] 注册失败", task.getTaskName(), e);
            }
        }
    }

    public void addOrUpdateTask(SysScheduler task) throws SchedulerException {
        JobDetail jobDetail = JobBuilder.newJob(SchedulerJob.class)
                .withIdentity(task.getTaskCode(), "DynamicTasks")
                .usingJobData("taskCode", task.getTaskCode())
                .build();

        jobDetail.getJobDataMap().put("task", task);

        CronScheduleBuilder cronSchedule = CronScheduleBuilder.cronSchedule(task.getCronExpr())
                .withMisfireHandlingInstructionDoNothing();

        Trigger trigger = TriggerBuilder.newTrigger()
                .withIdentity(task.getTaskCode() + "_trigger", "DynamicTasks")
                .withSchedule(cronSchedule)
                .build();

        if (quartzScheduler.checkExists(jobDetail.getKey())) {
            quartzScheduler.deleteJob(jobDetail.getKey());
        }

        quartzScheduler.scheduleJob(jobDetail, trigger);
        logger.info("✅ Quartz 注册任务 [{}] 成功 (cron={})", task.getTaskName(), task.getCronExpr());
    }

    public void removeTask(String taskCode) throws SchedulerException {
        JobKey key = new JobKey(taskCode, "DynamicTasks");
        if (quartzScheduler.checkExists(key)) {
            quartzScheduler.deleteJob(key);
            logger.info("🗑️ 已移除任务 [{}]", taskCode);
        }
    }

    public void startAll() throws SchedulerException {
        quartzScheduler.start();
    }

    public void stopAll() throws SchedulerException {
        quartzScheduler.standby();
    }

}
