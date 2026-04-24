package cn.weirdsky.jx3.jjcbot.component.cmd.impl;

import cn.weirdsky.jx3.jjcbot.component.ExecuteResult;
import cn.weirdsky.jx3.jjcbot.component.cmd.ICommand;
import cn.weirdsky.jx3.jjcbot.enums.Action;
import cn.weirdsky.jx3.jjcbot.service.ITeamService;
import cn.weirdsky.jx3.jjcbot.to.ChangeTeam;
import cn.weirdsky.jx3.jjcbot.to.HoldSpot;
import cn.weirdsky.jx3.jjcbot.ws.model.Sender;
import jakarta.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * 占坑
 */
@Component
public class HoldSpotTeamCommand implements ICommand {

    private final static Logger logger = LoggerFactory.getLogger(HoldSpotTeamCommand.class);

    @Resource
    private ITeamService teamService;

    private final String trigger = "占坑";

    @Override
    public String getTrigger() {
        return trigger;
    }

    @Override
    public ExecuteResult execute(String[] args, int outputTYpe, Sender sender, long groupId) {
        HoldSpot holdSpot = null;
        try {
            if (args.length == 2) { // 可选二段暂时未做
                holdSpot = teamService.HoldSpot2Team(groupId, sender.getUserId(), args[1]);
            } else if (args.length == 3) {
                holdSpot = teamService.HoldSpot2Team(groupId, sender.getUserId(), args[1], args[2]);
            }
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }
        ExecuteResult result = null;
        if (holdSpot != null) {
            result = new ExecuteResult();
            result.setCode(holdSpot.isCode());
            result.setTrigger(trigger);
            result.setOutput(holdSpot.getMsg());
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
