package cn.weirdsky.jx3.jjcbot.enums;

import lombok.Getter;

/**
 * qq消息类型
 */
@Getter
public enum QQMessageType {

    at(4),

    text(1),

    image(2);

    private final int value;

    QQMessageType(int value) {
        this.value = value;
    }
}
