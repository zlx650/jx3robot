package cn.weirdsky.jx3.jjcbot.service;

import cn.weirdsky.jx3.jjcbot.pojo.Command;

import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author zhut
 * @since 2025-05-26
 */
public interface ICommandService {

    Command queryCommandByTriggers(String triggerWord);

    List<Command> queryAllCommand();

}
