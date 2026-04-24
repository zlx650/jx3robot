package cn.weirdsky.jx3.jjcbot.component.cmd.impl;

import cn.weirdsky.jx3.jjcbot.component.ExecuteResult;
import cn.weirdsky.jx3.jjcbot.component.cmd.ICommand;
import cn.weirdsky.jx3.jjcbot.enums.Action;
import cn.weirdsky.jx3.jjcbot.service.IApplicationService;
import cn.weirdsky.jx3.jjcbot.to.LeaveApplication;
import cn.weirdsky.jx3.jjcbot.ws.model.Sender;
import jakarta.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * 求职成功（从求职列表移除）
 */
@Component
public class ApplicationSuccessCommand implements ICommand {
    private static final Logger logger = LoggerFactory.getLogger(ApplicationSuccessCommand.class);

    @Resource
    private IApplicationService applicationService;

    private final String trigger = "求职成功";

    @Override
    public String getTrigger() {
        return trigger;
    }

    @Override
    public ExecuteResult execute(String[] args, int outputType, Sender sender, long groupId) {
        LeaveApplication leaveApplication = null;
        try {
            leaveApplication = applicationService.FinishApplicationList(groupId, sender.getUserId());
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }

        ExecuteResult result = null;
        if (leaveApplication != null) {
            result = new ExecuteResult();
            result.setCode(leaveApplication.isCode());
            result.setTrigger(trigger);
            result.setOutput(leaveApplication.getMsg());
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
