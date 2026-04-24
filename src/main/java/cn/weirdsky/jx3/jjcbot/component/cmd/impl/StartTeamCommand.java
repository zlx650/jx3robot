package cn.weirdsky.jx3.jjcbot.component.cmd.impl;

import cn.weirdsky.jx3.jjcbot.component.ExecuteResult;
import cn.weirdsky.jx3.jjcbot.component.cmd.ICommand;
import cn.weirdsky.jx3.jjcbot.enums.Action;
import cn.weirdsky.jx3.jjcbot.service.ITeamService;
import cn.weirdsky.jx3.jjcbot.to.ChangeTeam;
import cn.weirdsky.jx3.jjcbot.ws.model.Sender;
import jakarta.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * 开打：队长标记队伍开打中
 */
@Component
public class StartTeamCommand implements ICommand {
    private static final Logger logger = LoggerFactory.getLogger(StartTeamCommand.class);

    @Resource
    private ITeamService teamService;

    private final String trigger = "开打";

    @Override
    public String getTrigger() {
        return trigger;
    }

    @Override
    public ExecuteResult execute(String[] args, int outputType, Sender sender, long groupId) {
        ChangeTeam changeTeam = null;
        try {
            if (args.length >= 2) {
                changeTeam = teamService.StartTeam(groupId, sender.getUserId(), args[1]);
            } else {
                changeTeam = teamService.StartTeam(groupId, sender.getUserId(), null);
            }
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }

        ExecuteResult result = null;
        if (changeTeam != null) {
            result = new ExecuteResult();
            result.setCode(changeTeam.isCode());
            result.setTrigger(trigger);
            result.setOutput(changeTeam.getMsg());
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
