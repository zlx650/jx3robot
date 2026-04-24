package cn.weirdsky.jx3.jjcbot.component.cmd.impl;

import cn.weirdsky.jx3.jjcbot.component.ExecuteResult;
import cn.weirdsky.jx3.jjcbot.component.cmd.ICommand;
import cn.weirdsky.jx3.jjcbot.enums.Action;
import cn.weirdsky.jx3.jjcbot.service.IApplicationService;
import cn.weirdsky.jx3.jjcbot.service.IRankService;
import cn.weirdsky.jx3.jjcbot.to.GetApplicationList;
import cn.weirdsky.jx3.jjcbot.to.GetRank;
import cn.weirdsky.jx3.jjcbot.vo.ApplicationVO;
import cn.weirdsky.jx3.jjcbot.ws.model.Sender;
import com.alibaba.fastjson2.JSONObject;
import jakarta.annotation.Resource;
import jx3api.api.http.data.member.recruit.MemberRecruitData;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 招募查询
 */
@Component
public class RankRecruitCommand implements ICommand {

    private final static Logger logger = LoggerFactory.getLogger(RankRecruitCommand.class);

    @Resource
    private IRankService rankService;

    private final String trigger = "招募查询";
    @Override
    public String getTrigger() {
        return trigger;
    }

    @Override
    public ExecuteResult execute(String[] args, int outputTYpe, Sender sender, long groupId) {
        GetRank getRank = null;
        try {
            if (args.length == 1) {
                getRank = rankService.GetRankList();
            } else if (args.length == 2) {
                getRank = rankService.GetRankList(args[1]);
            } else if (args.length == 3) {
                getRank = rankService.GetRankList(args[1], Integer.parseInt(args[2]));
            }
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }
        ExecuteResult result = null;
        if (getRank != null) {
            result = new ExecuteResult();
            result.setCode(getRank.isCode());
            JSONObject dataJson = new JSONObject();
            MemberRecruitData seekers = getRank.getData();
            dataJson.put("data", seekers.getData());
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
