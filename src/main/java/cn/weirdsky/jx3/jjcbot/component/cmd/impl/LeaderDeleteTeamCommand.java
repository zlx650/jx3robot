package cn.weirdsky.jx3.jjcbot.component.cmd.impl;

import cn.weirdsky.jx3.jjcbot.component.CQ;
import cn.weirdsky.jx3.jjcbot.component.ExecuteResult;
import cn.weirdsky.jx3.jjcbot.component.cmd.ICommand;
import cn.weirdsky.jx3.jjcbot.enums.Action;
import cn.weirdsky.jx3.jjcbot.pojo.GameCharacter;
import cn.weirdsky.jx3.jjcbot.service.ITeamService;
import cn.weirdsky.jx3.jjcbot.to.DeleteTeam;
import cn.weirdsky.jx3.jjcbot.to.JoinTeam;
import cn.weirdsky.jx3.jjcbot.ws.model.Sender;
import jakarta.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * 解散队伍
 */
@Component
public class LeaderDeleteTeamCommand implements ICommand {
    private final static Logger logger = LoggerFactory.getLogger(LeaderDeleteTeamCommand.class);

    @Resource
    private ITeamService teamService;

    private final String trigger = "解散队伍";

    @Override
    public String getTrigger() {
        return trigger;
    }

    @Override
    public ExecuteResult execute(String[] args, int outputTYpe, Sender sender, long groupId) {
        DeleteTeam deleteTeam = null;
        try {
            deleteTeam = teamService.DeleteTeamByName(groupId, sender.getUserId(), args[1]);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }
        ExecuteResult result = null;
        if (deleteTeam != null) {
            List<Long> users;
            if (deleteTeam.getData() != null) {
                users = deleteTeam.getData().stream().map(GameCharacter::getUserId).toList();
            } else {
                users = new ArrayList<>();
            }
            result = new ExecuteResult();
            result.setCode(deleteTeam.isCode());
            result.setTrigger(trigger);
            result.setOutput(deleteTeam.getMsg());
            result.setHaveCQ(true);
            ArrayList<CQ> cqs = new ArrayList<>();
            for (Long user : users) {
                HashMap<String, String> data = new HashMap<>();
                data.put("qq", String.valueOf(user));
                cqs.add(new CQ("at", data));
            }
            result.setCq(cqs);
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
