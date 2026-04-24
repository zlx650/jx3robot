package cn.weirdsky.jx3.jjcbot.component.cmd.impl;

import cn.weirdsky.jx3.jjcbot.component.CQ;
import cn.weirdsky.jx3.jjcbot.component.ExecuteResult;
import cn.weirdsky.jx3.jjcbot.component.cmd.ICommand;
import cn.weirdsky.jx3.jjcbot.enums.Action;
import cn.weirdsky.jx3.jjcbot.service.IGameCharacterService;
import cn.weirdsky.jx3.jjcbot.to.BindGC;
import cn.weirdsky.jx3.jjcbot.to.GetGameCharacter;
import cn.weirdsky.jx3.jjcbot.to.UnBindGC;
import cn.weirdsky.jx3.jjcbot.vo.GameCharacterVO;
import cn.weirdsky.jx3.jjcbot.ws.model.Sender;
import jakarta.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 * 取消角色绑定
 */
@Component
public class UnBindGameCharacterCommand implements ICommand {

    private final static Logger logger = LoggerFactory.getLogger(UnBindGameCharacterCommand.class);

    @Resource
    private IGameCharacterService gameCharacterService;

    private final String trigger = "取消绑定";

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
        UnBindGC  unBindGC = null;
        try {
            unBindGC = this.gameCharacterService.UnBindRole(sender.getUserId(), groupId, Integer.parseInt(text));
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }
        ExecuteResult result = null;
        if (unBindGC != null) {
            result = new ExecuteResult();
            result.setCode(unBindGC.isCode());
            result.setTrigger(trigger);
            result.setOutput(unBindGC.getMsg());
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
