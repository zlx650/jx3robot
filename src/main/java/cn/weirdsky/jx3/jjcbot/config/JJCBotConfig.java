package cn.weirdsky.jx3.jjcbot.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;

@Configuration
@PropertySource(value = "classpath:jjcbot-cfg.properties", ignoreResourceNotFound = true)
public class JJCBotConfig {
    @Value("${jx3api.token:}")
    public String token;
    @Value("${jjcbot.user.gamecharacter.limit:3}")
    public int gcLimit;
    @Value("${tuilan.ticket:}")
    public String ticket;
    @Value("${jjcbot.default.server:唯我独尊}")
    public String defaultServer;
}
