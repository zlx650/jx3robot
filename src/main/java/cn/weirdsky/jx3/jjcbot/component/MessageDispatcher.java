package cn.weirdsky.jx3.jjcbot.component;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import cn.weirdsky.jx3.jjcbot.cached.CommandCached;
import cn.weirdsky.jx3.jjcbot.cached.WordCached;
import cn.weirdsky.jx3.jjcbot.component.cmd.ICommand;
import cn.weirdsky.jx3.jjcbot.consts.CommandConst;
import cn.weirdsky.jx3.jjcbot.enums.Action;
import cn.weirdsky.jx3.jjcbot.enums.PostMessageType;
import cn.weirdsky.jx3.jjcbot.enums.QQMessageType;
import cn.weirdsky.jx3.jjcbot.enums.QQRole;
import cn.weirdsky.jx3.jjcbot.pojo.Command;
import cn.weirdsky.jx3.jjcbot.service.IWordMappingService;
import cn.weirdsky.jx3.jjcbot.ws.model.Message;
import cn.weirdsky.jx3.jjcbot.ws.model.QQMessage;
import cn.weirdsky.jx3.jjcbot.ws.model.QQMessageData;
import cn.weirdsky.jx3.jjcbot.ws.model.Sender;
import cn.weirdsky.jx3.jjcbot.ws.request.WebSocketRequest;
import com.alibaba.fastjson2.JSONObject;
import jakarta.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class MessageDispatcher {
    private static final Logger logger = LoggerFactory.getLogger(MessageDispatcher.class);

    private final Map<String, ICommand> commands = new HashMap<>();
    private final Map<Long, Long> groupLastCommandTime = new ConcurrentHashMap<>();

    private static final String JX_KEY = "jx3_school";
    private static final String COMMAND_KEY = "command";
    private static final long GROUP_COMMAND_COOLDOWN_MS = 10_000L;
    private static final String GROUP_COMMAND_COOLDOWN_HINT = "模块冷却中，补药太急啦侠士（10s）";

    @Resource
    private CommandCached commandCached;
    @Resource
    private HtmlCoverPicTools htmlCoverPicTools;
    @Resource
    private WordCached wordCached;
    @Resource
    private IWordMappingService wordMappingService;

    @Autowired
    public MessageDispatcher(List<ICommand> commandList) {
        for (ICommand command : commandList) {
            commands.put(command.getTrigger(), command);
        }
    }

    public WebSocketRequest dispatch(Message message) {
        // 当前仅处理群消息
        if (!StrUtil.equals(message.getMessageType().toUpperCase(), PostMessageType.GROUP.toString())) {
            return null;
        }

        List<QQMessage> qqMessageList = message.getMessage();
        if (qqMessageList == null || qqMessageList.isEmpty()) {
            return null;
        }

        String text = null;
        for (QQMessage qqMessage : qqMessageList) {
            if (StrUtil.equals(qqMessage.getType(), QQMessageType.text.toString())) {
                QQMessageData data = qqMessage.getData().toJavaObject(QQMessageData.class);
                text = data.getText();
            }
        }
        if (text == null || StrUtil.isBlank(text.trim())) {
            return null;
        }
        text = text.trim();

        String[] params = new String[0];
        ExecuteResult executeResult;
        int stage = CommandConst.STAGE_ONE;
        String triggerWord = this.commandCached.stage2get(message.getSender().getUserId(), message.getGroupId());
        String rawTriggerWord = null;

        if (StrUtil.isNotBlank(triggerWord)) {
            stage = CommandConst.STAGE_TWO;
        } else {
            // Stage1 要求 @机器人，避免误触发普通聊天
            if (!isAtSelf(qqMessageList, message.getSelfId())) {
                return null;
            }
            params = text.split("\\s+");
            triggerWord = params[0];
            rawTriggerWord = triggerWord;

            // 快速路径：先直接查核心词映射，减少全量同义词遍历开销
            List<String> directCoreWord = wordMappingService.findCoreWord(triggerWord, COMMAND_KEY);
            if (directCoreWord != null && directCoreWord.size() == 1) {
                triggerWord = directCoreWord.getFirst();
            } else {
                Set<Object> allSynonyms = wordCached.getAllSynonyms(COMMAND_KEY);
                for (Object synonym : allSynonyms) {
                    String s = synonym.toString();
                    if (triggerWord.equals(s)) {
                        List<String> coreWord = wordMappingService.findCoreWord(s, COMMAND_KEY);
                        if (coreWord != null && coreWord.size() == 1) {
                            triggerWord = coreWord.getFirst();
                        }
                        break;
                    }
                }
            }
        }

        Command command = this.commandCached.get(triggerWord);
        if (command == null && rawTriggerWord != null && !rawTriggerWord.equals(triggerWord)) {
            logger.warn("命令同义词映射后未命中，回退原词: raw={}, mapped={}", rawTriggerWord, triggerWord);
            triggerWord = rawTriggerWord;
            command = this.commandCached.get(triggerWord);
        }
        if (command == null) {
            if (stage == CommandConst.STAGE_TWO) {
                return buildTextResponse(message, "当前会话已失效，请重新输入命令");
            }
            Set<Object> allSynonyms = wordCached.getAllSynonyms(JX_KEY);
            List<String> detectedCoreWords = new ArrayList<>();
            for (Object synonym : allSynonyms) {
                String s = synonym.toString();
                if (text.contains(s)) {
                    detectedCoreWords.add(s);
                }
            }

            if (!detectedCoreWords.isEmpty()) {
                List<String> allCoreWords = new ArrayList<>();
                for (String detectedCoreWord : detectedCoreWords) {
                    List<String> foundCoreWords = wordMappingService.findCoreWord(detectedCoreWord, JX_KEY);
                    if (foundCoreWords != null && !foundCoreWords.isEmpty()) {
                        allCoreWords.addAll(foundCoreWords);
                    }
                }
                if (allCoreWords.isEmpty()) {
                    return buildTextResponse(message, "未识别命令，请发送：帮助");
                }
                String[] coreWords = allCoreWords.toArray(new String[0]);
                command = this.commandCached.get("推荐");
                params = coreWords;
            } else {
                return buildTextResponse(message, "未识别命令，请发送：帮助");
            }
        }

        if (command == null) {
            return buildTextResponse(message, "未识别命令，请发送：帮助");
        }
        ICommand cmd = commands.get(command.getTriggerWord());
        if (cmd == null) {
            return buildTextResponse(message, "命令暂不可用，请稍后再试");
        }
        if (!tryAcquireGroupCommandPermit(message.getGroupId())) {
            return buildCooldownResponse(message);
        }

        if (stage == CommandConst.STAGE_ONE) {
            String msg = verifyCommand(params, command, message.getSender());
            if (StrUtil.isNotBlank(msg)) {
                executeResult = new ExecuteResult(msg);
            } else {
                executeResult = cmd.execute(params, command.getOutputType(), message.getSender(), message.getGroupId());
                if (executeResult == null) {
                    executeResult = new ExecuteResult("命令格式不正确，示例：" + command.getExamples());
                }
                if (command.getStage() == CommandConst.STAGE_TWO && executeResult.isCode()) {
                    this.commandCached.stage2save(executeResult.getTrigger(), message.getSender().getUserId(), message.getGroupId());
                }
            }
        } else {
            executeResult = cmd.stage2(text, command.getOutputType(), message.getSender(), message.getGroupId());
            if (executeResult == null) {
                executeResult = new ExecuteResult("命令格式不正确，请按提示重试");
            }
        }
        return buildWebSocketRequest(executeResult, message, command);
    }

    private WebSocketRequest buildWebSocketRequest(ExecuteResult executeResult, Message message, Command command) {
        JSONObject json = new JSONObject();
        json.put("group_id", message.getGroupId());
        List<QQMessage> list = new ArrayList<>();

        if (executeResult == null) {
            return null;
        }

        if (executeResult.getOutputType() == QQMessageType.image.getValue()) {
            try {
                QQMessage qqMessage = new QQMessage();
                qqMessage.setType(QQMessageType.image.toString());
                QQMessageData data = new QQMessageData();
                data.setFile(this.htmlCoverPicTools.coverBase64(command, executeResult.getOutput()));
                qqMessage.setData(JSONObject.parseObject(JSONObject.toJSONString(data)));
                list.add(qqMessage);
            } catch (Exception e) {
                logger.error("图片渲染失败, trigger={}", command == null ? "unknown" : command.getTriggerWord(), e);
                QQMessage qqMessage = new QQMessage();
                qqMessage.setType(QQMessageType.text.toString());
                QQMessageData data = new QQMessageData();
                data.setText("图片渲染失败，请稍后重试（可等待10秒后再试）");
                qqMessage.setData(JSONObject.parseObject(JSONObject.toJSONString(data)));
                list.add(qqMessage);
            }
        } else {
            QQMessage qqMessage = new QQMessage();
            qqMessage.setType(QQMessageType.text.toString());
            QQMessageData data = new QQMessageData();
            String output = executeResult.getOutput();
            if (StrUtil.isBlank(output)) {
                output = "命令执行失败，请检查参数或稍后重试";
            }
            data.setText(output);
            qqMessage.setData(JSONObject.parseObject(JSONObject.toJSONString(data)));
            list.add(qqMessage);
        }

        if (executeResult.isHaveCQ()) {
            List<CQ> cqs = executeResult.getCq();
            for (CQ cq : cqs) {
                QQMessage cqMessage = new QQMessage();
                cqMessage.setType(cq.getType());
                JSONObject data = new JSONObject();
                data.putAll(cq.getData());
                cqMessage.setData(data);
                list.add(cqMessage);
            }
        }

        json.put("message", list);
        json.put("auto_escape", false);
        WebSocketRequest webSocketRequest = new WebSocketRequest();
        webSocketRequest.setAction(executeResult.getAction().getCode());
        webSocketRequest.setParams(json);
        webSocketRequest.setEcho(IdUtil.fastSimpleUUID());
        return webSocketRequest;
    }

    private boolean isAtSelf(List<QQMessage> qqMessageList, long selfId) {
        for (QQMessage qqMessage : qqMessageList) {
            if (!StrUtil.equals(qqMessage.getType(), QQMessageType.at.toString())) {
                continue;
            }
            String qq = qqMessage.getData().getString("qq");
            if (StrUtil.equals(qq, String.valueOf(selfId))) {
                return true;
            }
        }
        return false;
    }

    private String verifyCommand(String[] params, Command command, Sender sender) {
        if (params.length < command.getParamCount()) {
            return "缺少参数，示例：" + command.getExamples();
        }

        int permission = QQRole.getPermission(sender.getRole());
        if (permission < command.getCmdPerm()) {
            return "权限不够，请联系管理员";
        }
        return null;
    }

    private boolean tryAcquireGroupCommandPermit(long groupId) {
        long now = System.currentTimeMillis();
        Long updated = groupLastCommandTime.compute(groupId, (key, last) -> {
            if (last == null || now - last >= GROUP_COMMAND_COOLDOWN_MS) {
                return now;
            }
            return last;
        });
        return updated != null && updated == now;
    }

    private WebSocketRequest buildCooldownResponse(Message message) {
        ExecuteResult executeResult = new ExecuteResult();
        executeResult.setCode(false);
        executeResult.setOutput(GROUP_COMMAND_COOLDOWN_HINT);
        executeResult.setOutputType(QQMessageType.text.getValue());
        executeResult.setAction(Action.SEND_GROUP_MSG);
        return buildWebSocketRequest(executeResult, message, null);
    }

    private WebSocketRequest buildTextResponse(Message message, String text) {
        ExecuteResult executeResult = new ExecuteResult();
        executeResult.setCode(false);
        executeResult.setOutput(text);
        executeResult.setOutputType(QQMessageType.text.getValue());
        executeResult.setAction(Action.SEND_GROUP_MSG);
        return buildWebSocketRequest(executeResult, message, null);
    }
}
