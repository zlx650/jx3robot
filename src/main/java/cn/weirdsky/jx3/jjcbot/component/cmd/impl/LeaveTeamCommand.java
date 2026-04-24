package cn.weirdsky.jx3.jjcbot.component.cmd.impl;

import cn.weirdsky.jx3.jjcbot.component.CQ;
import cn.weirdsky.jx3.jjcbot.component.ExecuteResult;
import cn.weirdsky.jx3.jjcbot.component.cmd.ICommand;
import cn.weirdsky.jx3.jjcbot.enums.Action;
import cn.weirdsky.jx3.jjcbot.service.IApplicationService;
import cn.weirdsky.jx3.jjcbot.service.ITeamService;
import cn.weirdsky.jx3.jjcbot.to.JoinTeam;
import cn.weirdsky.jx3.jjcbot.to.LeaveTeam;
import cn.weirdsky.jx3.jjcbot.ws.model.Sender;
import jakarta.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;

/**
 * 退出队伍
 */
@Component
public class LeaveTeamCommand implements ICommand {
    private final static Logger logger = LoggerFactory.getLogger(LeaveTeamCommand.class);

    @Resource
    private ITeamService teamService;

    private final String trigger = "退出队伍";
    @Override
    public String getTrigger() {
        return trigger;
    }

    @Override
    public ExecuteResult execute(String[] args, int outputTYpe, Sender sender, long groupId) {
        LeaveTeam leaveTeam = null;
        try {
            if (args.length < 2) {
                return new ExecuteResult("缺少参数，示例：退出队伍 队伍名（支持简写：退出队伍 队伍3 / 退出队伍 3）");
            }
            leaveTeam = teamService.LeaveTeamByName(groupId, sender.getUserId(), args[1]);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }
        ExecuteResult result = null;
        if (leaveTeam != null) {
            result = new ExecuteResult();
            result.setCode(leaveTeam.isCode());
            result.setTrigger(trigger);
            result.setOutput(leaveTeam.getMsg());
            result.setHaveCQ(true);
            HashMap<String, String> data = new HashMap<>();
            data.put("qq", String.valueOf(leaveTeam.getData()));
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
        return null;
    }
}
