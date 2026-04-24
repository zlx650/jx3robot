package cn.weirdsky.jx3.jjcbot.component.cmd.impl;

import cn.weirdsky.jx3.jjcbot.component.ExecuteResult;
import cn.weirdsky.jx3.jjcbot.component.cmd.ICommand;
import cn.weirdsky.jx3.jjcbot.enums.Action;
import cn.weirdsky.jx3.jjcbot.service.ITeamService;
import cn.weirdsky.jx3.jjcbot.to.BindGC;
import cn.weirdsky.jx3.jjcbot.to.ChangeTeam;
import cn.weirdsky.jx3.jjcbot.ws.model.Sender;
import jakarta.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * 修改队伍
 */
@Component
public class ChangeTeamDescCommand implements ICommand {


    private final static Logger logger = LoggerFactory.getLogger(ChangeTeamDescCommand.class);

    @Resource
    private ITeamService teamService;

    private final String trigger = "修改队伍";

    @Override
    public String getTrigger() {
        return trigger;
    }
    @Override
    public ExecuteResult execute(String[] args, int outputTYpe, Sender sender, long groupId) {
        ChangeTeam changeTeam = null;
        try {
            changeTeam = teamService.ChangeTeamByName(groupId, sender.getUserId(), args[1], args[2]);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }
        ExecuteResult result = null;
        if (changeTeam != null) {
            result = new ExecuteResult();
            result.setCode(changeTeam.isCode());
            result.setTrigger(trigger);
            result.setHaveCQ(false);
            result.setOutput(changeTeam.getMsg());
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
