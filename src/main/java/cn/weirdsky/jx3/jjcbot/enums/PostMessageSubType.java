package cn.weirdsky.jx3.jjcbot.enums;

/**
 * 表示消息子类型
 *
 * @author zhut
 */
public enum PostMessageSubType {
    /**
     * 好友
     */
    FRIEND,
    /**
     * 群聊
     */
    NORMAL,
    /**
     * 匿名
     */
    ANONYMOUS,
    /**
     * 群中自身发送
     */
    GROUP_SELF,
    /**
     * 群临时会话
     */
    GROUP,
    /**
     * 系统提示
     */
    NOTICE
}
