package cn.weirdsky.jx3.jjcbot.component.cmd.impl;

import cn.weirdsky.jx3.jjcbot.cached.CommandCached;
import cn.weirdsky.jx3.jjcbot.component.CQ;
import cn.weirdsky.jx3.jjcbot.component.ExecuteResult;
import cn.weirdsky.jx3.jjcbot.component.cmd.ICommand;
import cn.weirdsky.jx3.jjcbot.enums.Action;
import cn.weirdsky.jx3.jjcbot.pojo.GameCharacter;
import cn.weirdsky.jx3.jjcbot.service.IApplicationService;
import cn.weirdsky.jx3.jjcbot.service.IGameCharacterService;
import cn.weirdsky.jx3.jjcbot.to.GetGameCharacter;
import cn.weirdsky.jx3.jjcbot.to.JoinApplcation;
import cn.weirdsky.jx3.jjcbot.to.SetDefaultGC;
import cn.weirdsky.jx3.jjcbot.vo.GameCharacterVO;
import cn.weirdsky.jx3.jjcbot.ws.model.Sender;
import com.alibaba.fastjson2.JSONObject;
import jakarta.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 角色切换
 */
@Component
public class SwitchGameCharacterCommand implements ICommand {
    private final static Logger logger = LoggerFactory.getLogger(SwitchGameCharacterCommand.class);
    @Resource
    private IGameCharacterService  gameCharacterService;

    private final String trigger = "角色切换";
    @Override
    public String getTrigger() {
        return trigger;
    }

    @Override
    public ExecuteResult execute(String[] args, int outputTYpe, Sender sender, long groupId) {
        GetGameCharacter getGameCharacter = new GetGameCharacter();
        try {
            getGameCharacter = gameCharacterService.GetRoleList(sender.getUserId(), groupId);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }
        ExecuteResult result = null;
        if (getGameCharacter != null) {
            result = new ExecuteResult();
            result.setCode(getGameCharacter.isCode());
            result.setTrigger(trigger);
            result.setOutput(formatCharacters(getGameCharacter.getData()));
            result.setHaveCQ(true);
            HashMap<String, String> data = new HashMap<>();
            data.put("qq", String.valueOf(sender.getUserId()));
            ArrayList<CQ> cqs = new ArrayList<>();
            cqs.add(new CQ("at", data));
            result.setCq(cqs);
            result.setOutputType(outputTYpe);
            result.setAction(Action.SEND_GROUP_MSG);
        }
        return result;
    }

    @Override
    public ExecuteResult stage2(String text, int outputType, Sender sender, long groupId) {
        SetDefaultGC setDefaultGC = new SetDefaultGC();
        try {
            setDefaultGC = gameCharacterService.SetDefaultRole(sender.getUserId(), groupId, Integer.parseInt(text));
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }
        ExecuteResult result = null;
        if (setDefaultGC != null) {
            result = new ExecuteResult();
            result.setCode(setDefaultGC.isCode());
            result.setTrigger(trigger);
            result.setOutput(setDefaultGC.getMsg());
            result.setOutputType(outputType);
            result.setAction(Action.SEND_GROUP_MSG);
        }
        return result;
    }

    private String formatCharacters(List<GameCharacterVO> characters) {
        StringBuilder sb = new StringBuilder();
        int index = 1;
        for (GameCharacterVO gc : characters) {
            sb.append(gc.getInfo(index++));
            sb.append("\n");
        }
        return sb.append("请输入角色序号进行切换").toString();
    }

}
