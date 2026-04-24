package cn.weirdsky.jx3.jjcbot.ws.model;

import com.alibaba.fastjson2.JSONObject;
import com.alibaba.fastjson2.annotation.JSONField;
import lombok.Getter;
import lombok.Setter;

/**
 * QC码解析消息
 */
@Getter
@Setter
public class QQMessage {
    private String type;
    private JSONObject data;
}
