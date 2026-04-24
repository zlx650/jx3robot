package cn.weirdsky.jx3.jjcbot.component.cmd.impl;

import cn.weirdsky.jx3.jjcbot.component.CQ;
import cn.weirdsky.jx3.jjcbot.component.ExecuteResult;
import cn.weirdsky.jx3.jjcbot.component.cmd.ICommand;
import cn.weirdsky.jx3.jjcbot.enums.Action;
import cn.weirdsky.jx3.jjcbot.service.ITeamService;
import cn.weirdsky.jx3.jjcbot.to.ChangeTeam;
import cn.weirdsky.jx3.jjcbot.to.DelMember;
import cn.weirdsky.jx3.jjcbot.to.DeleteTeam;
import cn.weirdsky.jx3.jjcbot.ws.model.Sender;
import jakarta.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;

/**
 * 删除队友
 */
@Component
public class DeleteTeamMateCommand implements ICommand {

    private final static Logger logger = LoggerFactory.getLogger(ChangeTeamDescCommand.class);

    @Resource
    private ITeamService teamService;

    private final String trigger = "删除队友";

    @Override
    public String getTrigger() {
        return trigger;
    }

    @Override
    public ExecuteResult execute(String[] args, int outputTYpe, Sender sender, long groupId) {
        DelMember delMember = null;
        try {
            if (args.length == 2) {
                delMember = teamService.DelMemberFromTeam(groupId, sender.getUserId(), args[1]);
            } else if (args.length == 3) {
                delMember = teamService.DelMemberFromTeam(groupId, sender.getUserId(), args[1], args[2]);
            }
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }
        ExecuteResult result = null;
        if (delMember != null) {
            result = new ExecuteResult();
            result.setCode(delMember.isCode());
            result.setTrigger(trigger);
            result.setOutput(delMember.getMsg());
            if (delMember.getData() != 0) {
                result.setHaveCQ(true);
                HashMap<String, String> data = new HashMap<>();
                ArrayList<CQ> cqs = new ArrayList<>();
                data.put("qq", String.valueOf(delMember.getData()));
                cqs.add(new CQ("at", data));
                result.setCq(cqs);
            }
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
