package cn.weirdsky.jx3.jjcbot.cached;

import cn.weirdsky.jx3.jjcbot.consts.Cached;
import cn.weirdsky.jx3.jjcbot.pojo.WordMapping;
import cn.weirdsky.jx3.jjcbot.service.IWordMappingService;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class WordCached {
    private static final Logger logger = LoggerFactory.getLogger(WordCached.class);
    private static final String JX_KEY = "jx3_school";
    private static final String COMMAND_KEY = "command";

    @Resource
    private RedisTemplate<String, Object> redisTemplate;
    @Resource
    private IWordMappingService wordMappingService;
    @PostConstruct
    public void init() {
        ensureCacheExists();
    }

    /**
     * 确保Redis中有缓存，如果没有则初始化一次
     */
    private void ensureCacheExists() {
        try {
            if (Boolean.FALSE.equals(redisTemplate.hasKey(Cached.SYNONYM_SET_KEY.getKey()))) {
                logger.info("[WordMappingCache] Redis中无WORD缓存，开始初始化加载");
                refreshCache(JX_KEY);
            } else {
                logger.info("[WordMappingCache] 已检测到Redis中WORD缓存存在");
            }
            if (Boolean.FALSE.equals(redisTemplate.hasKey(Cached.COMMAND_SET_KEY.getKey()))) {
                logger.info("[WordMappingCache] Redis中无COMMAND缓存，开始初始化加载");
                refreshCache(COMMAND_KEY);
            } else {
                logger.info("[WordMappingCache] 已检测到Redis中COMMAND缓存存在");
            }
        } catch (Exception e) {
            logger.error("[WordMappingCache] 初始化Redis缓存失败", e);
        }
    }

    public void refreshCache(String type) {
        List<WordMapping> list = wordMappingService.getAllEnabledMappings(type);
        Set<String> synonyms = list.stream()
                .map(WordMapping::getSynonymWord)
                .collect(Collectors.toSet());

        if (type.equals(COMMAND_KEY)) {
            redisTemplate.delete(Cached.COMMAND_SET_KEY.getKey());
            if (!synonyms.isEmpty()) {
                redisTemplate.opsForSet().add(Cached.COMMAND_SET_KEY.getKey(), synonyms.toArray());
            }
            logger.info("[WordCached] Redis同义词COMMAND缓存刷新成功，共加载 {} 个同义词", synonyms.size());
        } else if (type.equals(JX_KEY)) {
            redisTemplate.delete(Cached.SYNONYM_SET_KEY.getKey());
            if (!synonyms.isEmpty()) {
                redisTemplate.opsForSet().add(Cached.SYNONYM_SET_KEY.getKey(), synonyms.toArray());
            }
            logger.info("[WordCached] Redis同义词SCHOOL缓存刷新成功，共加载 {} 个同义词", synonyms.size());
        }
    }

    /**
     * 获取所有映射（用于遍历匹配整句）
     */
    public Set<Object> getAllSynonyms(String type) {
        String KEY = type.equals(COMMAND_KEY) ? Cached.COMMAND_SET_KEY.getKey() : Cached.SYNONYM_SET_KEY.getKey();
        Set<Object> allSynonyms = redisTemplate.opsForSet().members(KEY);
        if (allSynonyms == null || allSynonyms.isEmpty()) {
            if (type.equals(COMMAND_KEY)) {
                refreshCache(COMMAND_KEY);
            } else if (type.equals(JX_KEY)) {
                refreshCache(JX_KEY);
            }
            allSynonyms = redisTemplate.opsForSet().members(KEY);
        }
        return allSynonyms;
    }
}
