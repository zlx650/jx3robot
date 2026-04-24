package cn.weirdsky.jx3.jjcbot.component.cmd.impl;

import cn.weirdsky.jx3.jjcbot.component.ExecuteResult;
import cn.weirdsky.jx3.jjcbot.component.cmd.ICommand;
import cn.weirdsky.jx3.jjcbot.enums.Action;
import cn.weirdsky.jx3.jjcbot.service.ITeamService;
import cn.weirdsky.jx3.jjcbot.to.CreateTeam;
import cn.weirdsky.jx3.jjcbot.ws.model.Sender;
import jakarta.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.StringJoiner;

/**
 * 创建55队伍（语法糖）
 * 创建55队伍 队伍名 队伍描述 [开打时间]
 */
@Component
public class Create55TeamCommand implements ICommand {
    private static final Logger logger = LoggerFactory.getLogger(Create55TeamCommand.class);

    @Resource
    private ITeamService teamService;

    private final String trigger = "创建55队伍";

    @Override
    public String getTrigger() {
        return trigger;
    }

    @Override
    public ExecuteResult execute(String[] args, int outputType, Sender sender, long groupId) {
        if (args.length < 3) {
            return new ExecuteResult("格式：创建55队伍 队伍名称 队伍描述 [开打时间]");
        }
        String teamName = args[1];
        StringJoiner joiner = new StringJoiner(" ");
        for (int i = 2; i < args.length; i++) {
            joiner.add(args[i]);
        }
        String desc = joiner.toString();
        CreateTeam createTeam = null;
        try {
            createTeam = teamService.CreateTeam2Group(groupId, sender.getUserId(), 55, teamName, desc);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }
        ExecuteResult result = null;
        if (createTeam != null) {
            result = new ExecuteResult();
            result.setCode(createTeam.isCode());
            result.setTrigger(trigger);
            result.setOutput(createTeam.getMsg());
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
