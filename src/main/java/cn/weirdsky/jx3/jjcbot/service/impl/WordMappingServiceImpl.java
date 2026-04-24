package cn.weirdsky.jx3.jjcbot.service.impl;

import cn.weirdsky.jx3.jjcbot.mapper.WordMappingMapper;
import cn.weirdsky.jx3.jjcbot.pojo.WordMapping;
import cn.weirdsky.jx3.jjcbot.service.IWordMappingService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

@Service
public class WordMappingServiceImpl implements IWordMappingService {

    @Resource
    private WordMappingMapper wordMappingMapper;

    @Override
    public List<String> findCoreWord(String input, String type) {
        String normalizedInput = input.trim();
        List<String> coreWord = wordMappingMapper.findCoreWord(normalizedInput, type);
        if (coreWord == null) {
            return Collections.singletonList(normalizedInput);
        }
        return coreWord;
    }

    public List<WordMapping> getAllEnabledMappings(String type) {
        return wordMappingMapper.selectList(
                new LambdaQueryWrapper<WordMapping>()
                        .eq(WordMapping::getContextType, type)
                        .eq(WordMapping::getIsEnabled, 1)
                        .eq(WordMapping::getDelState, 0)
        );
    }

}
