package cn.weirdsky.jx3.jjcbot.config;

import java.util.HashMap;
import java.util.Map;
import java.util.ResourceBundle;

/**
 * 读取服务器配置
 */
public class JX3ServerConfig {
    public static final Map<String, Object> serverMap;

    static {
        serverMap = new HashMap<>();
        ResourceBundle bundle = ResourceBundle.getBundle("jx3-server");
        for (String key : bundle.keySet()) {
            serverMap.put(key, bundle.getString(key));
        }
    }
}
