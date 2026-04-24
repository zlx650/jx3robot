package cn.weirdsky.jx3.jjcbot.component.cmd.impl;

import cn.hutool.core.util.NumberUtil;
import cn.weirdsky.jx3.jjcbot.component.ExecuteResult;
import cn.weirdsky.jx3.jjcbot.component.cmd.ICommand;
import cn.weirdsky.jx3.jjcbot.enums.Action;
import cn.weirdsky.jx3.jjcbot.service.IGameCharacterService;
import cn.weirdsky.jx3.jjcbot.to.BindGC;
import cn.weirdsky.jx3.jjcbot.ws.model.Sender;
import jakarta.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * 角色绑定
 * 当前支持：
 * 1) 角色绑定 角色名 心法
 * 2) 角色绑定 修改 心法
 * 3) 角色绑定 修改 序号 心法
 */
@Component
public class BindGameCharacterCommand implements ICommand {

    private static final Logger logger = LoggerFactory.getLogger(BindGameCharacterCommand.class);

    @Resource
    private IGameCharacterService gameCharacterService;

    private final String trigger = "角色绑定";

    @Override
    public String getTrigger() {
        return trigger;
    }

    @Override
    public ExecuteResult execute(String[] args, int outputTYpe, Sender sender, long groupId) {
        BindGC bindGC = null;
        try {
            if (args.length == 3) {
                if ("修改".equals(args[1])) {
                    String kungfu = args[2];
                    bindGC = this.gameCharacterService.UpdateRoleManual(sender.getUserId(), groupId, null, kungfu);
                } else {
                    String name = args[1];
                    String kungfu = args[2];
                    // 不再要求区服，默认走手动绑定（服务端会自动填默认区服）
                    bindGC = this.gameCharacterService.BindRoleManual(null, name, kungfu, groupId, sender.getUserId());
                }
            } else if (args.length == 4) {
                if ("修改".equals(args[1])) {
                    if (!NumberUtil.isInteger(args[2])) {
                        return new ExecuteResult("请输入正确的角色序号（整数）");
                    }
                    Integer bindRank = Integer.parseInt(args[2]);
                    String kungfu = args[3];
                    bindGC = this.gameCharacterService.UpdateRoleManual(sender.getUserId(), groupId, bindRank, kungfu);
                } else {
                    return new ExecuteResult("不再需要填写区服，请使用：角色绑定 角色名 心法");
                }
            } else {
                return new ExecuteResult("请输入正确格式：角色绑定 <角色名> <心法>，或 角色绑定 修改 <心法>，或 角色绑定 修改 <序号> <心法>");
            }
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }
        ExecuteResult result = null;
        if (bindGC != null) {
            result = new ExecuteResult();
            result.setCode(bindGC.isCode());
            result.setTrigger(trigger);
            result.setOutput(bindGC.getMsg());
            result.setOutputType(outputTYpe);
            result.setAction(Action.SEND_GROUP_MSG);
        }
        return result;
    }

    @Override
    public ExecuteResult stage2(String text, int outputType, Sender sender, long groupId) {
        return null;
    }
}
