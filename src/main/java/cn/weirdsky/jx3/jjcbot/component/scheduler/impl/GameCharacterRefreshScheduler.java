package cn.weirdsky.jx3.jjcbot.component.scheduler.impl;

import cn.weirdsky.jx3.jjcbot.component.scheduler.IScheduler;
import cn.weirdsky.jx3.jjcbot.pojo.SysScheduler;
import cn.weirdsky.jx3.jjcbot.service.IGameCharacterService;
import cn.weirdsky.jx3.jjcbot.to.RefreshGC;
import jakarta.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class GameCharacterRefreshScheduler implements IScheduler {

    private final static Logger logger = LoggerFactory.getLogger(GameCharacterRefreshScheduler.class);

    public static final String COMPONENT_NAME = "gameCharacterRefresh";

    @Resource
    private IGameCharacterService gameCharacterService;

    @Override
    public String getComponentName() {
        return COMPONENT_NAME;
    }

    @Override
    public void executeTask(SysScheduler task) {
        RefreshGC refreshGC = gameCharacterService.RefreshGameCharacter();
        if (refreshGC.isCode()) {
            logger.info("刷新角色成功，" + refreshGC.getMsg());
        } else {
            logger.info("刷新角色失败，" + refreshGC.getMsg());
        }
    }
}
