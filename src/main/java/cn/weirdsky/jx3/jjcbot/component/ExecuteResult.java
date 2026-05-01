package cn.weirdsky.jx3.jjcbot.component;

import cn.weirdsky.jx3.jjcbot.enums.Action;
import cn.weirdsky.jx3.jjcbot.enums.QQMessageType;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

/**
 * 执行结果
 */
@Getter
@Setter
@NoArgsConstructor
public class ExecuteResult {
    /* 执行结果 */
    private boolean code;
    /* 错误信息 */
    private String msg;
    /* 触发符 */
    private String trigger;
    /* 输出形式：当前统一文字回复，历史值2也按文字处理 */
    private int outputType;
    /* 输出内容 */
    private String output;
    /* 执行后动作 */
    private Action action;
    /* 拥有CQ */
    private boolean isHaveCQ;
    /* CQ信息 */
    private List<CQ> cq;

    /**
     * 失败
     * @param msg 错误信息
     */
    public ExecuteResult(String msg) {
        this.code = false;
        this.msg = msg;
        this.outputType = QQMessageType.text.getValue();
        this.output = msg;
        this.action = Action.SEND_GROUP_MSG;
    }
}
