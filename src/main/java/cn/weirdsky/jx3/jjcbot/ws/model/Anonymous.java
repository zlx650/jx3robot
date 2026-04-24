package cn.weirdsky.jx3.jjcbot.ws.model;

/**
 * 匿名信息
 *
 * @author zhut
 */
public class Anonymous {
    /* 匿名用户 ID */
    private long id;
    /* 匿名用户名称 */
    private String name;
    /* 匿名用户 flag, 在调用禁言 API 时需要传入 */
    private String flag;
}
