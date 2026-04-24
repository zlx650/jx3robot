package cn.weirdsky.jx3.jjcbot.component.scheduler;

import cn.weirdsky.jx3.jjcbot.pojo.SysScheduler;

public interface IScheduler {

    String getComponentName();

    void executeTask(SysScheduler task);
}
