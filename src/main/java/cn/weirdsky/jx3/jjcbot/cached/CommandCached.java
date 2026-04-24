package cn.weirdsky.jx3.jjcbot.cached;

import cn.weirdsky.jx3.jjcbot.consts.Cached;
import cn.weirdsky.jx3.jjcbot.pojo.Command;
import cn.weirdsky.jx3.jjcbot.service.impl.CommandServiceImpl;
import jakarta.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Component
public class CommandCached {

    private static final Logger logger = LoggerFactory.getLogger(CommandCached.class);

    @Resource
    private RedisTemplate<String, Object> redisTemplate;
    @Resource
    private CommandServiceImpl commandService;

    public void save(Command command) {
        String key = Cached.COMMAND.getKey() + command.getTriggerWord();
        this.redisTemplate.opsForValue().set(key, command, 30, TimeUnit.MINUTES);
    }

    public Command get(String triggerWord) {
        String key = Cached.COMMAND.getKey() + triggerWord;
        Command command = null;
        try {
            command = (Command) this.redisTemplate.opsForValue().get(key);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }
        if (command == null) {
            command = this.commandService.queryCommandByTriggers(triggerWord);
            if (command != null) {
                save(command);
            }
        }
        return command;
    }

    /**
     * 二段命令缓存
     * @param triggerWord 指令
     * @param userId qq号
     * @param groupId 群号
     */
    public void stage2save(String triggerWord, long userId, long groupId) {
        String key = Cached.COMMAND_STAGE_2.getKey() + groupId + ":" + userId;
        this.redisTemplate.opsForValue().set(key, triggerWord, 10, TimeUnit.SECONDS);
    }

    /**
     * 二段命令缓存
     * @param userId qq号
     * @param groupId 群号
     */
    public String stage2get(long userId, long groupId) {
        String key = Cached.COMMAND_STAGE_2.getKey() + groupId + ":" + userId;
        String triggerWord = null;
        try {
            triggerWord = (String) this.redisTemplate.opsForValue().get(key);
            if (triggerWord != null) {
                this.redisTemplate.delete(key);
            }
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }
        return triggerWord;
    }
}
