package cn.weirdsky.jx3.jjcbot.component.scheduler.impl;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import cn.weirdsky.jx3.jjcbot.cached.CommandCached;
import cn.weirdsky.jx3.jjcbot.component.ExecuteResult;
import cn.weirdsky.jx3.jjcbot.component.cmd.ICommand;
import cn.weirdsky.jx3.jjcbot.component.cmd.impl.JoinApplicationCommand;
import cn.weirdsky.jx3.jjcbot.component.scheduler.IScheduler;
import cn.weirdsky.jx3.jjcbot.config.JJCBotConfig;
import cn.weirdsky.jx3.jjcbot.enums.QQMessageType;
import cn.weirdsky.jx3.jjcbot.pojo.Command;
import cn.weirdsky.jx3.jjcbot.pojo.SysScheduler;
import cn.weirdsky.jx3.jjcbot.service.IGroupService;
import cn.weirdsky.jx3.jjcbot.ws.WebSocketServer;
import cn.weirdsky.jx3.jjcbot.ws.model.Message;
import cn.weirdsky.jx3.jjcbot.ws.model.QQMessage;
import cn.weirdsky.jx3.jjcbot.ws.model.QQMessageData;
import cn.weirdsky.jx3.jjcbot.ws.request.WebSocketRequest;
import com.alibaba.fastjson2.JSONObject;
import jakarta.annotation.Resource;
import jx3api.api.http.ApiService;
import jx3api.api.http.BaseResult;
import jx3api.api.http.data.server.ServerCheckData;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class ServerMinitorScheduler implements IScheduler {

    private final static Logger logger = LoggerFactory.getLogger(ServerMinitorScheduler.class);

    public static final String COMPONENT_NAME = "serverStatusTask";

    @Resource
    private JJCBotConfig jjcBotConfig;
    @Resource
    private ApiService apiService;
    @Resource
    private RedisTemplate<String, Object> redisTemplate;
    @Resource
    private IGroupService groupService;
    @Override
    public String getComponentName() {
        return COMPONENT_NAME;
    }

    @Override
    public void executeTask(SysScheduler task) {
        final String key = "server:status:" + jjcBotConfig.defaultServer;
        int status = 0;
        BaseResult<ServerCheckData> baseResult = this.apiService.serverCheck(jjcBotConfig.defaultServer);
//        logger.info("正在获取服务器状态...");
        if (baseResult.getCode() == 200) {
            ServerCheckData serverCheckData = baseResult.getData();
            status = serverCheckData.getStatus();
        }
        Integer redisStatus = (Integer) this.redisTemplate.opsForValue().get(key);
        String msg = null;
        if (redisStatus != null && redisStatus != status) {
            if (status==1) {
                msg = jjcBotConfig.defaultServer + " 开服了 (●'◡'●)";
            } else {
                msg = jjcBotConfig.defaultServer + " 进入维护 ┭┮﹏┭┮";
            }
        }
        this.redisTemplate.opsForValue().set(key, status);
        if (StrUtil.isNotBlank(msg)) {
            WebSocketRequest webSocketRequest = new WebSocketRequest();
            webSocketRequest.setAction("send_group_msg");
            for (String s : groupService.getGroupList()) {
                Message message = new Message();
                List<QQMessage> list = new ArrayList<>();
                JSONObject json = new JSONObject();
                QQMessage qqMessage = new QQMessage();
                QQMessageData data = new QQMessageData();

                message.setGroupId(Long.parseLong(s));
                qqMessage.setType(QQMessageType.text.toString());
                data.setText(msg);
                qqMessage.setData(JSONObject.parseObject(JSONObject.toJSONString(data)));
                list.add(qqMessage);
                json.put("message", list);
                json.put("group_id", message.getGroupId());
                json.put("auto_escape", false);
                webSocketRequest.setParams(json);
                webSocketRequest.setEcho(IdUtil.fastSimpleUUID());
                WebSocketServer.sendBroadMessage(JSONObject.toJSONString(webSocketRequest));
                logger.info("群" + s + "已发送消息：" + msg);
            }


        }
    }

}
