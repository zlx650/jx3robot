package cn.weirdsky.jx3.jjcbot.service;

import cn.weirdsky.jx3.jjcbot.pojo.WordMapping;

import java.util.List;

public interface IWordMappingService {

    List<String> findCoreWord(String input, String type);

    List<WordMapping> getAllEnabledMappings(String type);
}
