package cn.weirdsky.jx3.jjcbot.component.cmd;

import cn.weirdsky.jx3.jjcbot.component.ExecuteResult;
import cn.weirdsky.jx3.jjcbot.ws.model.Sender;

/**
 * 指令
 */
public interface ICommand {
    /**
     * 获取触发符
     * @return trigger
     */
    String getTrigger();

    /**
     * 执行
     */
    ExecuteResult execute(String[] args, int outputTYpe, Sender sender, long groupId);

    /**
     * 二段内容
     */
    ExecuteResult stage2(String text, int outputType, Sender sender, long groupId);
}
