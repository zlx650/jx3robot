package cn.weirdsky.jx3.jjcbot.component.cmd.impl;

import cn.weirdsky.jx3.jjcbot.component.ExecuteResult;
import cn.weirdsky.jx3.jjcbot.component.cmd.ICommand;
import cn.weirdsky.jx3.jjcbot.enums.Action;
import cn.weirdsky.jx3.jjcbot.service.IApplicationService;
import cn.weirdsky.jx3.jjcbot.service.ITeamService;
import cn.weirdsky.jx3.jjcbot.to.GetApplicationList;
import cn.weirdsky.jx3.jjcbot.to.TeamList;
import cn.weirdsky.jx3.jjcbot.vo.ApplicationVO;
import cn.weirdsky.jx3.jjcbot.vo.TeamVO;
import cn.weirdsky.jx3.jjcbot.ws.model.Sender;
import com.alibaba.fastjson2.JSONObject;
import jakarta.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 查询已有队伍
 */
@Component
public class TeamListCommand implements ICommand {
    private final static Logger logger = LoggerFactory.getLogger(TeamListCommand.class);

    @Resource
    private ITeamService teamService;

    private final String trigger = "查看队伍";
    @Override
    public String getTrigger() {
        return trigger;
    }

    @Override
    public ExecuteResult execute(String[] args, int outputTYpe, Sender sender, long groupId) {
        TeamList teamList = null;
        try {
            if (args.length == 1) {
                teamList = teamService.GetTeamListNoMode(groupId);
            } else if (args.length == 2) {
                teamList = teamService.GetTeamListWithMode(groupId, Integer.parseInt(args[1]));
            }
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }
        ExecuteResult result = null;
        if (teamList != null) {
            result = new ExecuteResult();
            result.setCode(teamList.isCode());
            JSONObject dataJson = new JSONObject();
            List<TeamVO> data = teamList.getData();
            dataJson.put("data", data);
            result.setTrigger(trigger);
            result.setOutput(String.valueOf(dataJson));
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
