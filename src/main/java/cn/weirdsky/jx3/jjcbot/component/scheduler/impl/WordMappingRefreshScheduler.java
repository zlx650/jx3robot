package cn.weirdsky.jx3.jjcbot.component.scheduler.impl;

import cn.weirdsky.jx3.jjcbot.cached.WordCached;
import cn.weirdsky.jx3.jjcbot.component.scheduler.IScheduler;
import cn.weirdsky.jx3.jjcbot.pojo.SysScheduler;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class WordMappingRefreshScheduler implements IScheduler {

    private final static Logger logger = LoggerFactory.getLogger(WordMappingRefreshScheduler.class);

    public static final String COMPONENT_NAME = "wordMappingRefresh";

    @Resource
    private WordCached wordCached;

    @Override
    public String getComponentName() {
        return COMPONENT_NAME;
    }

    @Override
    public void executeTask(SysScheduler task) {
        String taskParams = task.getTaskParams();

        ObjectMapper mapper = new ObjectMapper();
        try {
            JsonNode node = mapper.readTree(taskParams);
            JsonNode typeNode = node.get("type");
            if (typeNode != null && typeNode.isArray()) {
                for (JsonNode item : typeNode) {
                    String value = item.asText();
                    wordCached.refreshCache(value);
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

    }
}
