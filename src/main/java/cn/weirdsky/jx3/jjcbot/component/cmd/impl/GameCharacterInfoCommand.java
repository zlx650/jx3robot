package cn.weirdsky.jx3.jjcbot.component.cmd.impl;

import cn.weirdsky.jx3.jjcbot.component.CQ;
import cn.weirdsky.jx3.jjcbot.component.ExecuteResult;
import cn.weirdsky.jx3.jjcbot.component.cmd.ICommand;
import cn.weirdsky.jx3.jjcbot.enums.Action;
import cn.weirdsky.jx3.jjcbot.service.IGameCharacterService;
import cn.weirdsky.jx3.jjcbot.to.BindGC;
import cn.weirdsky.jx3.jjcbot.to.GetGameCharacter;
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
 * 角色信息（兼容“玩家信息”同义词）
 * 1) 查询：角色信息 / 玩家信息
 * 2) 更新：玩家信息 角色名 JJC分数 心法
 */
@Component
public class GameCharacterInfoCommand implements ICommand {

    private static final Logger logger = LoggerFactory.getLogger(GameCharacterInfoCommand.class);

    @Resource
    private IGameCharacterService gameCharacterService;

    private final String trigger = "角色信息";

    @Override
    public String getTrigger() {
        return trigger;
    }

    @Override
    public ExecuteResult execute(String[] args, int outputType, Sender sender, long groupId) {
        if (args.length >= 4) {
            String roleName = args[1];
            String jjcRaw = args[2];
            String kungfu = args[3];
            if (!cn.hutool.core.util.NumberUtil.isInteger(jjcRaw)) {
                return new ExecuteResult("格式错误，示例：玩家信息 叶小杈 2500 冰心诀");
            }
            BindGC bindGC;
            try {
                bindGC = gameCharacterService.UpdateRoleProfileByName(
                        sender.getUserId(),
                        groupId,
                        roleName,
                        kungfu,
                        Integer.parseInt(jjcRaw)
                );
            } catch (Exception e) {
                logger.error(e.getMessage(), e);
                return new ExecuteResult("玩家信息更新失败，请稍后重试");
            }
            ExecuteResult result = new ExecuteResult();
            result.setCode(bindGC.isCode());
            result.setTrigger(trigger);
            result.setOutput(bindGC.getMsg());
            result.setOutputType(outputType);
            result.setAction(Action.SEND_GROUP_MSG);
            return result;
        }

        GetGameCharacter getGameCharacter = null;
        try {
            getGameCharacter = gameCharacterService.GetRoleByUser(sender.getUserId(), groupId);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }
        if (getGameCharacter == null || !getGameCharacter.isCode() || getGameCharacter.getData() == null || getGameCharacter.getData().isEmpty()) {
            return new ExecuteResult("未找到默认角色，请先绑定或切换默认角色");
        }

        List<GameCharacterVO> characterData = getGameCharacter.getData();
        ExecuteResult result = new ExecuteResult();
        result.setCode(true);
        result.setTrigger(trigger);
        result.setOutput(formatCharacter(characterData.getFirst()));
        if (characterData.size() == 1) {
            result.setHaveCQ(true);
            HashMap<String, String> data = new HashMap<>();
            ArrayList<CQ> cqs = new ArrayList<>();
            data.put("qq", String.valueOf(sender.getUserId()));
            cqs.add(new CQ("at", data));
            result.setCq(cqs);
        }
        result.setOutputType(outputType);
        result.setAction(Action.SEND_GROUP_MSG);
        return result;
    }

    private String formatCharacter(GameCharacterVO gc) {
        return "玩家信息\n" +
                "角色：" + gc.getGcName() + "\n" +
                "心法：" + gc.getGcKungfu() + "\n" +
                "服务器：" + gc.getServerCode() + "\n" +
                "JJC：" + gc.getJjcRank();
    }

    @Override
    public ExecuteResult stage2(String text, int outputType, Sender sender, long groupId) {
        return null;
    }
}
