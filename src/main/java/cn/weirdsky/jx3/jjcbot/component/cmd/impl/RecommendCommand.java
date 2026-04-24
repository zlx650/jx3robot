package cn.weirdsky.jx3.jjcbot.component.cmd.impl;

import cn.weirdsky.jx3.jjcbot.component.CQ;
import cn.weirdsky.jx3.jjcbot.component.ExecuteResult;
import cn.weirdsky.jx3.jjcbot.component.cmd.ICommand;
import cn.weirdsky.jx3.jjcbot.enums.Action;
import cn.weirdsky.jx3.jjcbot.service.IApplicationService;
import cn.weirdsky.jx3.jjcbot.service.IGameCharacterService;
import cn.weirdsky.jx3.jjcbot.service.ITeamService;
import cn.weirdsky.jx3.jjcbot.to.*;
import cn.weirdsky.jx3.jjcbot.vo.ApplicationVO;
import cn.weirdsky.jx3.jjcbot.vo.GameCharacterVO;
import cn.weirdsky.jx3.jjcbot.vo.RecommendVO;
import cn.weirdsky.jx3.jjcbot.vo.TeamVO;
import cn.weirdsky.jx3.jjcbot.ws.model.Sender;
import com.alibaba.fastjson2.JSONObject;
import jakarta.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * 推荐队伍
 */
@Component
public class RecommendCommand implements ICommand {
    private final static Logger logger = LoggerFactory.getLogger(RecommendCommand.class);

    @Resource
    private IApplicationService applicationService;

    private final String trigger = "推荐";
    @Override
    public String getTrigger() {
        return trigger;
    }

    @Override
    public ExecuteResult execute(String[] args, int outputTYpe, Sender sender, long groupId) {
        ExecuteResult result = null;
        if (args.length == 0 || args == null) {
            return result;
        }
        Set<String> triggerWords = Set.of("二二", "三三", "五五", "等");
        String wuKeyword = "无界";
        boolean wu_boolean = Arrays.asList(args).contains(wuKeyword);
        boolean containsTrigger = Arrays.stream(args)
                .anyMatch(triggerWords::contains);
//        containsTrigger = true;
        if (containsTrigger) {
            List<String> filteredArgs = Arrays.stream(args)
                    .filter(arg -> !triggerWords.contains(arg))
                    .toList();
            if (!filteredArgs.isEmpty()) {
                List<RecommendVO> recommendVOList = new ArrayList<>();
                String msg = null;
                for (String school : filteredArgs) {
                    if (wu_boolean) {
                        school = school + "·悟";
                    }
                    logger.info("获取对应心法：{}", school);
                    RecommendList recommendList = applicationService.GetRecommendListBySchool(groupId, school);
                    List<RecommendVO> data = recommendList.getData();
                    msg = recommendList.getMsg();
                    if (data != null) {
                        recommendVOList.addAll(data);
                    }
                }
                if (recommendVOList.isEmpty()) {
                    return result;
                }
                result = new ExecuteResult();
                result.setCode(true);
                result.setTrigger(trigger);
                result.setOutput(formatCharacters(recommendVOList));
                result.setOutputType(outputTYpe);
                result.setAction(Action.SEND_GROUP_MSG);
                result.setHaveCQ(false);
            }
        }
        return result;
    }

    @Override
    public ExecuteResult stage2(String text, int outputType, Sender sender, long groupId) {
        ExecuteResult result = null;
        int id;
        try {
            id = Integer.parseInt(text);
        } catch (Exception e) {
            return result;
        }
        RecommendApp recommendApp = null;
        try {
            recommendApp = applicationService.GetRecommendApplication(groupId, id);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }
        if (recommendApp != null) {
            result = new ExecuteResult();
            result.setCode(recommendApp.isCode());
            result.setTrigger(trigger);
            result.setOutput(recommendApp.getMsg());
            result.setHaveCQ(true);
            HashMap<String, String> data = new HashMap<>();
            data.put("qq", String.valueOf(recommendApp.getData()));
            ArrayList<CQ> cqs = new ArrayList<>();
            cqs.add(new CQ("at", data));
            result.setCq(cqs);
            result.setOutputType(outputType);
            result.setAction(Action.SEND_GROUP_MSG);
        }
        return result;
    }

    private String formatCharacters(List<RecommendVO> recommendVOList) {
        StringBuilder sb = new StringBuilder();
        sb.append("检测到需求，现具有以下推荐：\n");
        for (RecommendVO re : recommendVOList) {
            sb.append(re.toString());
            sb.append("\n");
        }
        logger.info("推荐结果：{}", sb);
        return sb.append("如有需要请在10秒内输入编号，将为您@该成员！").toString();
    }
}
