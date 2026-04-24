package cn.weirdsky.jx3.jjcbot.enums;

/**
 *  表示上报类型,
 *
 * @author zhut
 */
public enum PostType {
    /**
     * 消息, 例如, 群聊消息
     */
    MESSAGE,
    /**
     * 消息发送，例如，bot发送在群里的消息
     */
    MESSAGE_SENT,
    /**
     * 请求, 例如, 好友申请
     */
    REQUEST,
    /**
     * 通知, 例如, 群成员增加
     */
    NOTICE,
    /**
     * 元事件, 例如, go-cqhttp 心跳包
     */
    META_EVENT
}
