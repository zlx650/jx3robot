package cn.weirdsky.jx3.jjcbot.ws.model;

import com.alibaba.fastjson2.annotation.JSONField;

/**
 * 请求上报
 *
 * @author zhut
 */
public class Request {
    /* 事件发生的unix时间戳 */
    private long time;
    /* 收到事件的机器人的 QQ 号 */
    @JSONField(name = "self_id")
    private long selfId;
    /* 表示该上报的类型, 消息, 消息发送, 请求, 通知, 或元事件 */
    @JSONField(name = "post_type")
    private String postType;
    /* 请求类型 */
    @JSONField(name = "request_type")
    private String requestType;
}
