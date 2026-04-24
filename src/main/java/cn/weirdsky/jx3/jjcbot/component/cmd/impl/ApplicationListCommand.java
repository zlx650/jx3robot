package cn.weirdsky.jx3.jjcbot.component.cmd.impl;

import cn.weirdsky.jx3.jjcbot.component.ExecuteResult;
import cn.weirdsky.jx3.jjcbot.component.cmd.ICommand;
import cn.weirdsky.jx3.jjcbot.enums.Action;
import cn.weirdsky.jx3.jjcbot.service.IApplicationService;
import cn.weirdsky.jx3.jjcbot.service.IGameCharacterService;
import cn.weirdsky.jx3.jjcbot.to.BindGC;
import cn.weirdsky.jx3.jjcbot.to.GetApplicationList;
import cn.weirdsky.jx3.jjcbot.vo.ApplicationVO;
import cn.weirdsky.jx3.jjcbot.ws.model.Sender;
import com.alibaba.fastjson2.JSONObject;
import jakarta.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 求职列表
 */
@Component
public class ApplicationListCommand implements ICommand {

    private final static Logger logger = LoggerFactory.getLogger(ApplicationListCommand.class);

    @Resource
    private IApplicationService applicationService;

    private final String trigger = "求职列表";
    @Override
    public String getTrigger() {
        return trigger;
    }

    @Override
    public ExecuteResult execute(String[] args, int outputTYpe, Sender sender, long groupId) {
        String mode = null;
        if (args.length == 2) {
            mode = args[1];
        }
        GetApplicationList getApplicationList = new GetApplicationList();
        try {
            if (mode != null) {
                getApplicationList = applicationService.GetApplicationListByGroup(groupId, Integer.parseInt(mode));
            } else {
                getApplicationList = applicationService.GetApplicationListByGroup(groupId);
            }
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }
        ExecuteResult result = null;
        if (getApplicationList != null) {
            result = new ExecuteResult();
            result.setCode(getApplicationList.isCode());
            JSONObject dataJson = new JSONObject();
            List<ApplicationVO> seekers = getApplicationList.getData();
            dataJson.put("seekers", seekers);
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
