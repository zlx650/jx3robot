package cn.weirdsky.jx3.jjcbot.enums;

import lombok.Getter;

@Getter
public enum Action {
    /**
     * 发送群聊
     */
    SEND_GROUP_MSG("send_group_msg");

    private final String code;

    Action(String code) {
        this.code = code;
    }

}
