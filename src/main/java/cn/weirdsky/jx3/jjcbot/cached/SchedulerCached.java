package cn.weirdsky.jx3.jjcbot.cached;

import cn.weirdsky.jx3.jjcbot.consts.Cached;
import cn.weirdsky.jx3.jjcbot.pojo.SysScheduler;
import cn.weirdsky.jx3.jjcbot.service.ISchedulerService;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;

@Component
public class SchedulerCached {
    private static final Logger logger = LoggerFactory.getLogger(SchedulerCached.class);

    private static final Integer SCHEDULER_TYPE = 1;
    private static final Integer SCHEDULER_TEMP_TYPE = 2;

    @Resource
    private RedisTemplate<String, Object> redisTemplate;
    @Resource
    private ISchedulerService schedulerService;

    @PostConstruct
    public void init() {
        ensureCacheExists();
    }

    /**
     * 确保Redis中有缓存，如果没有则初始化一次
     */
    private void ensureCacheExists() {
        try {
            if (Boolean.FALSE.equals(redisTemplate.hasKey(Cached.SCHEDULER_KEY.getKey()))) {
                logger.info("[SchedulerCached] Redis中无Scheduler缓存，开始初始化加载");
                refreshCache(SCHEDULER_TYPE);
            } else {
                logger.info("[SchedulerCached] 已检测到Redis中Scheduler缓存存在");
            }
            if (Boolean.FALSE.equals(redisTemplate.hasKey(Cached.SCHEDULER_TEMP_KEY.getKey()))) {
                logger.info("[SchedulerCached] Redis中无Scheduler_Temp缓存，开始初始化加载");
                refreshCache(SCHEDULER_TEMP_TYPE);
            } else {
                logger.info("[SchedulerCached] 已检测到Redis中Scheduler_Temp缓存存在");
            }
        } catch (Exception e) {
            logger.error("[SchedulerCached] 初始化Redis的Scheduler缓存失败", e);
        }
    }

    public void refreshCache(Integer type) {
        List<SysScheduler> activeTasks = schedulerService.getActiveTasks(type);
        if (Objects.equals(type, SCHEDULER_TYPE)) {
            redisTemplate.delete(Cached.SCHEDULER_KEY.getKey());
            if (!activeTasks.isEmpty()) {
                redisTemplate.opsForSet().add(Cached.SCHEDULER_KEY.getKey(), activeTasks.toArray());
            }
            logger.info("[SchedulerCached] Redis定时任务缓存刷新成功，共加载 {} 个定时任务", activeTasks.size());
        } else if (Objects.equals(type, SCHEDULER_TEMP_TYPE)) {
            redisTemplate.delete(Cached.SCHEDULER_TEMP_KEY.getKey());
            if (!activeTasks.isEmpty()) {
                redisTemplate.opsForSet().add(Cached.SCHEDULER_TEMP_KEY.getKey(), activeTasks.toArray());
            }
            logger.info("[SchedulerCached] Redis临时定时任务缓存刷新成功，共加载 {} 个临时定时任务", activeTasks.size());
        }
    }

    /**
     * 获取所有定时任务
     */
    public List<SysScheduler> getAllScheduler(Integer type) {
        List<SysScheduler> activeTasks = new ArrayList<>();
        String KEY = Objects.equals(type, SCHEDULER_TYPE) ? Cached.SCHEDULER_KEY.getKey() : Cached.SCHEDULER_TEMP_KEY.getKey();

        logger.info("[SchedulerCached] Redis中的Scheduler正在刷新...");
        refreshCache(type);
        Set<Object> cachedSet = redisTemplate.opsForSet().members(KEY);

        if (cachedSet != null && !cachedSet.isEmpty()) {
            for (Object obj : cachedSet) {
                if (obj instanceof SysScheduler sysScheduler) {
                    activeTasks.add(sysScheduler);
                } else {
                    logger.warn("[SchedulerCached] Redis中存在非Scheduler类型对象：{}", obj);
                }
            }
        }
        return activeTasks;
    }

}
