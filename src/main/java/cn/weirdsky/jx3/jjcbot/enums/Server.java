package cn.weirdsky.jx3.jjcbot.enums;

import lombok.Getter;

@Getter
public enum Server {

    WMX("唯我独尊"),
    SMZ("双梦镇");

    private final String serverName;

    Server(String serverName) {
        this.serverName = serverName;
    }
}
