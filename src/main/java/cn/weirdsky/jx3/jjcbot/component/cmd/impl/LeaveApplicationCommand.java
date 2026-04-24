package cn.weirdsky.jx3.jjcbot.component.cmd.impl;

import cn.weirdsky.jx3.jjcbot.component.ExecuteResult;
import cn.weirdsky.jx3.jjcbot.component.cmd.ICommand;
import cn.weirdsky.jx3.jjcbot.enums.Action;
import cn.weirdsky.jx3.jjcbot.service.IApplicationService;
import cn.weirdsky.jx3.jjcbot.to.JoinApplcation;
import cn.weirdsky.jx3.jjcbot.to.LeaveApplication;
import cn.weirdsky.jx3.jjcbot.ws.model.Sender;
import jakarta.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * 取消求职
 */
@Component
public class LeaveApplicationCommand implements ICommand {
    private final static Logger logger = LoggerFactory.getLogger(LeaveApplicationCommand.class);

    @Resource
    private IApplicationService applicationService;

    private final String trigger = "取消求职";
    @Override
    public String getTrigger() {
        return trigger;
    }

    @Override
    public ExecuteResult execute(String[] args, int outputTYpe, Sender sender, long groupId) {
        LeaveApplication leaveApplication = null;
        try {
            leaveApplication = applicationService.LeaveApplicationList(groupId, sender.getUserId());
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }
        ExecuteResult result = null;
        if (leaveApplication != null) {
            result = new ExecuteResult();
            result.setCode(leaveApplication.isCode());
            result.setTrigger(trigger);
            result.setOutput(leaveApplication.getMsg());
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
