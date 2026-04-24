package cn.weirdsky.jx3.jjcbot.config;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.Resource;
import jx3api.api.config.ApiProperties;
import jx3api.api.http.ApiService;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;

@Configuration
public class JX3APIServiceConfig {

    @Resource
    private JJCBotConfig jx3botConfig;

    @Bean
    public ApiService getJx3ApiService() {
        ApiProperties apiProperties = new ApiProperties();
        apiProperties.setApiToken(jx3botConfig.token);
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
        objectMapper.setSerializationInclusion(JsonInclude.Include.NON_EMPTY);
        objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        return new ApiService(apiProperties, objectMapper);
    }

}
