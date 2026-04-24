package cn.weirdsky.jx3.jjcbot.ws.model;

import com.alibaba.fastjson2.annotation.JSONField;

/**
 * 元事件上报
 *
 * @author zhut
 */
public class MetaEvent {
    /* 事件发生的unix时间戳 */
    private long time;
    /* 收到事件的机器人的 QQ 号 */
    @JSONField(name = "self_id")
    private long selfId;
    /* 表示该上报的类型, 消息, 消息发送, 请求, 通知, 或元事件 */
    @JSONField(name = "post_type")
    private String postType;
    /* 元数据类型 */
    @JSONField(name = "meta_event_type")
    private String metaEventType;
}
