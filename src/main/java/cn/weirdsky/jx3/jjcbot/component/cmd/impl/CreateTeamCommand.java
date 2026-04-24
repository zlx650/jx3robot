package cn.weirdsky.jx3.jjcbot.component.cmd.impl;

import cn.weirdsky.jx3.jjcbot.component.ExecuteResult;
import cn.weirdsky.jx3.jjcbot.component.cmd.ICommand;
import cn.weirdsky.jx3.jjcbot.enums.Action;
import cn.weirdsky.jx3.jjcbot.service.IGameCharacterService;
import cn.weirdsky.jx3.jjcbot.service.ITeamService;
import cn.weirdsky.jx3.jjcbot.to.BindGC;
import cn.weirdsky.jx3.jjcbot.to.CreateTeam;
import cn.weirdsky.jx3.jjcbot.ws.model.Sender;
import jakarta.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * 创建队伍
 */
@Component
public class CreateTeamCommand implements ICommand {

    private final static Logger logger = LoggerFactory.getLogger(CreateTeamCommand.class);

    @Resource
    private ITeamService teamService;

    private final String trigger = "创建队伍";

    @Override
    public String getTrigger() {
        return trigger;
    }

    @Override
    public ExecuteResult execute(String[] args, int outputTYpe, Sender sender, long groupId) {
        CreateTeam createTeam = null;
        try {
            if (args.length == 2) {
                createTeam = teamService.CreateTeam2Group(groupId, sender.getUserId(), args[1]);
            } else if (args.length == 3) {
                if (args[1].equals("33") ||  args[1].equals("22") ||  args[1].equals("55")) {
                    createTeam = teamService.CreateTeam2Group(groupId, sender.getUserId(), Integer.parseInt(args[1]), args[2]);
                }
            } else if (args.length == 4) {
                if (args[3].equals("旗舰") || args[3].equals("无界") || args[3].equals("PC")) {
                    if (args[3].equals("无界")) {
                        args[3] = String.valueOf(1);
                    } else {
                        args[3] = String.valueOf(0);
                    }
                    createTeam = teamService.CreateTeam2Group(groupId, sender.getUserId(), Integer.parseInt(args[1]), args[2], Integer.parseInt(args[3]));
                } else {
                    createTeam = teamService.CreateTeam2Group(groupId, sender.getUserId(), Integer.parseInt(args[1]), args[2], args[3]);
                }
            } else if (args.length == 5) {
                if (args[4].equals("无界")) {
                    args[4] = String.valueOf(1);
                } else {
                    args[4] = String.valueOf(0);
                }
                createTeam = teamService.CreateTeam2Group(groupId, sender.getUserId(), Integer.parseInt(args[1]), args[2], args[3], Integer.parseInt(args[4]));
            } else if (args.length == 6) {
                createTeam = teamService.CreateTeam2Group(groupId, sender.getUserId(), Integer.parseInt(args[1]), args[2], args[3], args[4], args[5]);
            } else if (args.length == 7) {
                if (args[6].equals("无界")) {
                    args[6] = String.valueOf(1);
                } else {
                    args[6] = String.valueOf(0);
                }
                createTeam = teamService.CreateTeam2Group(groupId, sender.getUserId(), Integer.parseInt(args[1]), args[2], args[3], args[4], args[5], Integer.parseInt(args[6]));
            }
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }
        ExecuteResult result = null;
        if (createTeam != null) {
            result = new ExecuteResult();
            result.setCode(createTeam.isCode());
            result.setTrigger(trigger);
            result.setOutput(createTeam.getMsg());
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
