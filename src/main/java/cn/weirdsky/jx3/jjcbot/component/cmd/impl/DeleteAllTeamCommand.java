package cn.weirdsky.jx3.jjcbot.component.cmd.impl;

import cn.weirdsky.jx3.jjcbot.component.ExecuteResult;
import cn.weirdsky.jx3.jjcbot.component.cmd.ICommand;
import cn.weirdsky.jx3.jjcbot.enums.Action;
import cn.weirdsky.jx3.jjcbot.pojo.GameCharacter;
import cn.weirdsky.jx3.jjcbot.service.ITeamService;
import cn.weirdsky.jx3.jjcbot.to.DeleteTeam;
import cn.weirdsky.jx3.jjcbot.ws.model.Sender;
import jakarta.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.List;
/**
 * 强行解散所有队伍
 */
@Component
public class DeleteAllTeamCommand implements ICommand {

    private final static Logger logger = LoggerFactory.getLogger(DeleteAllTeamCommand.class);

    @Resource
    private ITeamService teamService;

    private final String trigger = "强行解散所有队伍";

    @Override
    public String getTrigger() {
        return trigger;
    }

    @Override
    public ExecuteResult execute(String[] args, int outputTYpe, Sender sender, long groupId) {
        DeleteTeam deleteTeam = null;
        try {
            deleteTeam = teamService.DeleteTeamNoArg(groupId);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }
        ExecuteResult result = null;
        if (deleteTeam != null) {
            result = new ExecuteResult();
            result.setCode(deleteTeam.isCode());
            result.setTrigger(trigger);
            result.setOutput(deleteTeam.getMsg());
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
