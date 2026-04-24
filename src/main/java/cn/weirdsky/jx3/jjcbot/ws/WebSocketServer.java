package cn.weirdsky.jx3.jjcbot.ws;

import cn.hutool.core.util.StrUtil;
import cn.weirdsky.jx3.jjcbot.component.MessageDispatcher;
import cn.weirdsky.jx3.jjcbot.enums.PostType;
import cn.weirdsky.jx3.jjcbot.ws.model.Message;
import cn.weirdsky.jx3.jjcbot.ws.request.WebSocketRequest;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import jakarta.websocket.OnClose;
import jakarta.websocket.OnError;
import jakarta.websocket.OnMessage;
import jakarta.websocket.OnOpen;
import jakarta.websocket.Session;
import jakarta.websocket.server.PathParam;
import jakarta.websocket.server.ServerEndpoint;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@Component
@ServerEndpoint("/ws/jjcbot/{qq}")
public class WebSocketServer {

    private static final Logger logger = LoggerFactory.getLogger(WebSocketServer.class);
    private static final int MAX_LOG_PAYLOAD_LENGTH = 512;

    private static MessageDispatcher messageDispatcher;

    private static final AtomicInteger onlineCount = new AtomicInteger(0);
    private static final ConcurrentHashMap<Long, WebSocketServer> webSocketMap = new ConcurrentHashMap<>();

    private Session session;
    private long qq;

    @Autowired
    public void setMessageDispatcher(MessageDispatcher messageDispatcher) {
        WebSocketServer.messageDispatcher = messageDispatcher;
    }

    @OnOpen
    public void onOpen(Session session, @PathParam("qq") long qq) {
        this.session = session;
        this.qq = qq;

        WebSocketServer previous = webSocketMap.put(qq, this);
        if (previous == null) {
            onlineCount.incrementAndGet();
        } else {
            previous.closeSilently();
        }
        logger.info("机器人:{}, 当前在线机器人数为:{}", qq, onlineCount.get());
    }

    @OnClose
    public void onClose() {
        WebSocketServer removed = webSocketMap.remove(qq);
        if (removed != null) {
            onlineCount.decrementAndGet();
        }
        logger.info("机器人退出:{}, 当前在线机器人数为:{}", qq, onlineCount.get());
    }

    @OnMessage
    public void onMessage(String message, Session session) {
        try {
            JSONObject messageJson = JSON.parseObject(message);
            long selfId = messageJson.getLongValue("self_id");
            String postType = messageJson.getString("post_type");
            String metaEventType = messageJson.getString("meta_event_type");
            String messageType = messageJson.getString("message_type");

            if (selfId != qq) {
                return;
            }

            boolean isHeartbeat = StrUtil.equalsIgnoreCase(postType, "meta_event")
                    && StrUtil.equalsIgnoreCase(metaEventType, "heartbeat");

            // Heartbeat volume is high; keep default INFO logs clean.
            if (!isHeartbeat && logger.isDebugEnabled()) {
                logger.debug(
                        "机器人:{}, post_type={}, meta_event_type={}, message_type={}, payload={}",
                        qq,
                        postType,
                        metaEventType,
                        messageType,
                        abbreviate(message)
                );
            }

            WebSocketRequest webSocketRequest = null;
            if (StrUtil.equalsIgnoreCase(postType, PostType.MESSAGE.toString())) {
                Message wsMessage = messageJson.toJavaObject(Message.class);
                webSocketRequest = messageDispatcher.dispatch(wsMessage);
            }
            if (webSocketRequest == null) {
                return;
            }
            sendMessage(JSONObject.toJSONString(webSocketRequest));
        } catch (Exception e) {
            logger.error("机器人:{}, 处理入站报文失败, payload={}", qq, abbreviate(message), e);
        }
    }

    @OnError
    public void onError(Session session, Throwable error) {
        logger.error("机器人:{}, 发生异常", this.qq, error);
    }

    public void sendMessage(String message) {
        try {
            if (this.session != null && this.session.isOpen()) {
                this.session.getBasicRemote().sendText(message);
            }
        } catch (Exception e) {
            logger.warn("发送消息失败，关闭连接: {}", this.session == null ? "null" : this.session.getId(), e);
            closeSilently();
            // map key is qq, not sessionId
            webSocketMap.remove(this.qq);
        }
    }

    public static void sendBroadMessage(String message) {
        for (WebSocketServer ws : webSocketMap.values()) {
            ws.sendMessage(message);
        }
    }

    private String abbreviate(String payload) {
        if (payload == null) {
            return "";
        }
        if (payload.length() <= MAX_LOG_PAYLOAD_LENGTH) {
            return payload;
        }
        return payload.substring(0, MAX_LOG_PAYLOAD_LENGTH) + "...(len=" + payload.length() + ")";
    }

    private void closeSilently() {
        if (this.session == null) {
            return;
        }
        try {
            this.session.close();
        } catch (IOException ignored) {
            // no-op
        }
    }
}
