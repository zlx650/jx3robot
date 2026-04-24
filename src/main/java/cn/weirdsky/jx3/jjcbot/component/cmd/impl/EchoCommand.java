package cn.weirdsky.jx3.jjcbot.component.cmd.impl;

import cn.weirdsky.jx3.jjcbot.component.CQ;
import cn.weirdsky.jx3.jjcbot.component.ExecuteResult;
import cn.weirdsky.jx3.jjcbot.component.cmd.ICommand;
import cn.weirdsky.jx3.jjcbot.enums.Action;
import cn.weirdsky.jx3.jjcbot.service.ITeamService;
import cn.weirdsky.jx3.jjcbot.ws.model.Sender;
import jakarta.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;

@Component
public class EchoCommand implements ICommand {

    private final static Logger logger = LoggerFactory.getLogger(EchoCommand.class);

    private final String trigger = "公告";
    @Override
    public String getTrigger() {
        return trigger;
    }

    @Override
    public ExecuteResult execute(String[] args, int outputTYpe, Sender sender, long groupId) {
        logger.info("收到公告指令，发送公告：" + args[0]);
        ExecuteResult result = new ExecuteResult();
        result.setCode(true);
        result.setTrigger(trigger);
        result.setOutput(args[0]);
        result.setOutputType(outputTYpe);
        result.setHaveCQ(true);
        HashMap<String, String> data = new HashMap<>();
        data.put("qq", "all");
        ArrayList<CQ> cqs = new ArrayList<>();
        cqs.add(new CQ("at", data));
        result.setCq(cqs);
        result.setAction(Action.SEND_GROUP_MSG);
        return result;
    }

    @Override
    public ExecuteResult stage2(String text, int outputType, Sender sender, long groupId) {
        return null;
    }
}
