package cn.weirdsky.jx3.jjcbot.component.cmd.impl;

import cn.weirdsky.jx3.jjcbot.component.ExecuteResult;
import cn.weirdsky.jx3.jjcbot.component.cmd.ICommand;
import cn.weirdsky.jx3.jjcbot.enums.Action;
import cn.weirdsky.jx3.jjcbot.pojo.Command;
import cn.weirdsky.jx3.jjcbot.service.ICommandService;
import cn.weirdsky.jx3.jjcbot.ws.model.Sender;
import com.alibaba.fastjson2.JSONObject;
import jakarta.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 帮助指令
 */
@Component
public class HelpCommand implements ICommand {

    private final static Logger logger = LoggerFactory.getLogger(HelpCommand.class);

    @Resource
    private ICommandService commandService;

    private final String trigger = "帮助";

    @Override
    public String getTrigger() {
        return trigger;
    }

    @Override
    public ExecuteResult execute(String[] args, int outputType, Sender sender, long groupId) {
        List<Command> commands = null;
        try {
            commands = commandService.queryAllCommand();
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }
        ExecuteResult result = new ExecuteResult();
        if (commands != null) {
            result.setCode(true);
            result.setTrigger(trigger);
            JSONObject dataJson = new JSONObject();
            dataJson.put("commandList", commands);
            result.setOutput(dataJson.toJSONString());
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
