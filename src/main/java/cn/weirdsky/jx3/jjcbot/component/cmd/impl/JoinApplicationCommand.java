package cn.weirdsky.jx3.jjcbot.component.cmd.impl;

import cn.hutool.core.util.NumberUtil;
import cn.weirdsky.jx3.jjcbot.component.ExecuteResult;
import cn.weirdsky.jx3.jjcbot.component.cmd.ICommand;
import cn.weirdsky.jx3.jjcbot.enums.Action;
import cn.weirdsky.jx3.jjcbot.service.IApplicationService;
import cn.weirdsky.jx3.jjcbot.to.JoinApplcation;
import cn.weirdsky.jx3.jjcbot.ws.model.Sender;
import jakarta.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.StringJoiner;

/**
 * 求职
 */
@Component
public class JoinApplicationCommand implements ICommand {
    private static final Logger logger = LoggerFactory.getLogger(JoinApplicationCommand.class);

    @Resource
    private IApplicationService applicationService;

    private final String trigger = "求职";

    @Override
    public String getTrigger() {
        return trigger;
    }

    @Override
    public ExecuteResult execute(String[] args, int outputType, Sender sender, long groupId) {
        JoinApplcation joinApplcation = new JoinApplcation();
        String displayName = sender.getCard();
        if (displayName == null || displayName.isBlank()) {
            displayName = sender.getNickname();
        }
        if (displayName == null || displayName.isBlank()) {
            displayName = String.valueOf(sender.getUserId());
        }
        try {
            if (args.length == 2) {
                joinApplcation = applicationService.JoinApplicationList(groupId, sender.getUserId(), args[1], displayName);
            } else if (args.length >= 3 && NumberUtil.isInteger(args[1])) {
                int mode = Integer.parseInt(args[1]);
                StringJoiner joiner = new StringJoiner(" ");
                for (int i = 2; i < args.length; i++) {
                    if (args[i] != null && !args[i].isBlank()) {
                        joiner.add(args[i]);
                    }
                }
                String desc = joiner.toString();
                if (desc.isBlank()) {
                    desc = "求职";
                }
                joinApplcation = applicationService.JoinApplicationList(groupId, sender.getUserId(), mode, desc, displayName);
            } else if (args.length >= 3) {
                StringJoiner joiner = new StringJoiner(" ");
                for (int i = 1; i < args.length; i++) {
                    if (args[i] != null && !args[i].isBlank()) {
                        joiner.add(args[i]);
                    }
                }
                String desc = joiner.toString();
                if (desc.isBlank()) {
                    desc = "求职";
                }
                joinApplcation = applicationService.JoinApplicationList(groupId, sender.getUserId(), desc, displayName);
            } else {
                joinApplcation = null;
            }
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            joinApplcation.setCode(false);
            joinApplcation.setMsg("求职失败，请检查参数或先绑定角色");
        }
        ExecuteResult result = null;
        if (joinApplcation != null) {
            result = new ExecuteResult();
            result.setCode(joinApplcation.isCode());
            result.setTrigger(trigger);
            String msg = joinApplcation.getMsg();
            if (msg == null || msg.isBlank()) {
                msg = "求职失败，请检查参数或稍后重试";
            }
            result.setOutput(msg);
            result.setOutputType(outputType);
            result.setAction(Action.SEND_GROUP_MSG);
        }
        return result;
    }

    @Override
    public ExecuteResult stage2(String text, int outputType, Sender sender, long groupId) {
        return null;
    }
}

