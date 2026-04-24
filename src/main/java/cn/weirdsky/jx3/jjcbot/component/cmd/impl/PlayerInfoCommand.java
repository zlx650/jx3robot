package cn.weirdsky.jx3.jjcbot.component.cmd.impl;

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

import java.util.List;

/**
 * 玩家信息
 * 1) 查询：玩家信息
 * 2) 更新：玩家信息 角色名 JJC分数 心法
 */
@Component
public class PlayerInfoCommand implements ICommand {
    private static final Logger logger = LoggerFactory.getLogger(PlayerInfoCommand.class);

    @Resource
    private IGameCharacterService gameCharacterService;

    private final String trigger = "玩家信息";

    @Override
    public String getTrigger() {
        return trigger;
    }

    @Override
    public ExecuteResult execute(String[] args, int outputType, Sender sender, long groupId) {
        // 查询自己的玩家信息
        if (args.length == 1) {
            return querySelf(outputType, sender, groupId);
        }

        // 更新玩家信息：玩家信息 叶小杈 2500 冰心诀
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

        return new ExecuteResult("格式错误。查询：玩家信息；更新：玩家信息 角色名 JJC分数 心法");
    }

    private ExecuteResult querySelf(int outputType, Sender sender, long groupId) {
        GetGameCharacter getGameCharacter = null;
        try {
            getGameCharacter = gameCharacterService.GetRoleByUser(sender.getUserId(), groupId);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }
        if (getGameCharacter == null || !getGameCharacter.isCode() || getGameCharacter.getData() == null || getGameCharacter.getData().isEmpty()) {
            return new ExecuteResult("未找到默认角色，请先绑定或设置默认角色");
        }
        List<GameCharacterVO> list = getGameCharacter.getData();
        GameCharacterVO gc = list.getFirst();
        String output = "玩家信息\n" +
                "角色：" + gc.getGcName() + "\n" +
                "心法：" + gc.getGcKungfu() + "\n" +
                "JJC：" + gc.getJjcRank() + "\n" +
                "服务器：" + gc.getServerCode();
        ExecuteResult result = new ExecuteResult();
        result.setCode(true);
        result.setTrigger(trigger);
        result.setOutput(output);
        result.setOutputType(outputType);
        result.setAction(Action.SEND_GROUP_MSG);
        return result;
    }

    @Override
    public ExecuteResult stage2(String text, int outputType, Sender sender, long groupId) {
        return null;
    }
}
