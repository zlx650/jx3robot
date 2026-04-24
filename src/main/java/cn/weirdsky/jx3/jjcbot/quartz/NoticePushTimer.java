package cn.weirdsky.jx3.jjcbot.quartz;

import cn.hutool.core.util.StrUtil;
import cn.weirdsky.jx3.jjcbot.component.ExecuteResult;
import cn.weirdsky.jx3.jjcbot.config.JJCBotConfig;
import cn.weirdsky.jx3.jjcbot.enums.QQMessageType;
import cn.weirdsky.jx3.jjcbot.ws.WebSocketServer;
import cn.weirdsky.jx3.jjcbot.ws.request.WebSocketRequest;
import jakarta.annotation.Resource;
import jx3api.api.http.ApiService;
import jx3api.api.http.BaseResult;
import jx3api.api.http.data.server.ServerCheckData;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 定时推送公告信息
 */
@Component
public class NoticePushTimer {

    @Resource
    private JJCBotConfig jjcBotConfig;
    @Resource
    private ApiService apiService;
    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    /**
     * 开服活动
     */
//    @Scheduled(fixedRate = 30000)
    public void pushServerStatus() {
        final String key = "server:status:" + jjcBotConfig.defaultServer;
        int status = 0;
        BaseResult<ServerCheckData> baseResult = this.apiService.serverCheck(jjcBotConfig.defaultServer);
        if (baseResult.getCode() == 200) {
            ServerCheckData serverCheckData = baseResult.getData();
            status = serverCheckData.getStatus();
        }
        Integer redisStatus = (Integer) this.redisTemplate.opsForValue().get(key);
        String msg = null;
        if (redisStatus != null && redisStatus != status) {
            if (status==1) {
                msg = jjcBotConfig.defaultServer + "开服了";
            } else {
                msg = jjcBotConfig.defaultServer + "进入维护";
            }
        }
        this.redisTemplate.opsForValue().set(key, status);
        if (StrUtil.isNotBlank(msg)) {
            ExecuteResult executeResult = new ExecuteResult();
            executeResult.setCode(true);
            executeResult.setOutput(msg);
            executeResult.setOutputType(QQMessageType.text.getValue());
            //TODO
        }
    }
}
