package cn.weirdsky.jx3.jjcbot.component.scheduler.impl;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import cn.weirdsky.jx3.jjcbot.component.scheduler.IScheduler;
import cn.weirdsky.jx3.jjcbot.enums.QQMessageType;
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
import jx3api.api.http.data.saohua.SaohuaRandomData;
import jx3api.api.http.data.server.ServerCheckData;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class SaohuaScheduler  implements IScheduler {

    private final static Logger logger = LoggerFactory.getLogger(SaohuaScheduler.class);

    public static final String COMPONENT_NAME = "saohuaScheduler";

    @Resource
    private ApiService apiService;
    @Resource
    private IGroupService groupService;

    @Override
    public String getComponentName() {
        return COMPONENT_NAME;
    }

    @Override
    public void executeTask(SysScheduler task) {
        BaseResult<SaohuaRandomData> baseResult = this.apiService.saohuaRandom();
        String msg = null;
        if (baseResult.getCode() == 200) {
            SaohuaRandomData data = baseResult.getData();
            msg = data.getText();
        }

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
