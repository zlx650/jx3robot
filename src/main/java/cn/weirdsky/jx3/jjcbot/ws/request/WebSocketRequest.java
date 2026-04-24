package cn.weirdsky.jx3.jjcbot.ws.request;

import com.alibaba.fastjson2.JSONObject;
import lombok.Getter;
import lombok.Setter;

/**
 * go-cqhttp请求
 *
 * @author zhut
 */
@Setter
@Getter
public class WebSocketRequest {
    /* 请求URL */
    private String action;
    /* 请求体 */
    private JSONObject params;
    /* 补充，唯一标识符 */
    private String echo;
}
