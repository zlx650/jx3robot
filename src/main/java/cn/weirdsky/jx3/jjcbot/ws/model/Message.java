package cn.weirdsky.jx3.jjcbot.ws.model;

import com.alibaba.fastjson2.annotation.JSONField;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 消息上报
 *
 * @author zhut
 */
@Getter
@Setter
public class Message {
    /* 事件发生的unix时间戳 */
    private long time;
    /* 收到事件的机器人的 QQ 号 */
    @JSONField(name = "self_id")
    private long selfId;
    /* 表示该上报的类型, 消息, 消息发送, 请求, 通知, 或元事件 */
    @JSONField(name = "post_type")
    private String postType;
    /* 消息类型 */
    @JSONField(name = "message_type")
    private String messageType;
    /* 表示消息的子类型 */
    @JSONField(name = "sub_type")
    private String subType;
    /* 消息 ID */
    @JSONField(name = "message_id")
    private long messageId;
    /* 发送者QQ号 */
    @JSONField(name = "user_id")
    private long userId;
    /* 一个消息链 */
    private List<QQMessage> message;
    /* CQ码格式的消息 */
    @JSONField(name = "raw_message")
    private String rawMessage;
    /* 字体 */
    private int font;
    /* 发送者信息 */
    private Sender sender;
    /* 群号 */
    @JSONField(name = "group_id")
    private long groupId;
    /* 目标 */
    @JSONField(name = "target_id")
    private long targetId;
}
