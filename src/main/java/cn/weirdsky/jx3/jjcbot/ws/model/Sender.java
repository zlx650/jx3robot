package cn.weirdsky.jx3.jjcbot.ws.model;

import com.alibaba.fastjson2.annotation.JSONField;
import lombok.Getter;
import lombok.Setter;

/**
 * 发送者信息
 *
 * @author zhut
 */
@Setter
@Getter
public class Sender {
    @JSONField(name = "user_id")
    private long userId;
    /* 昵称 */
    private String nickname;
    /* 性别：male、female、unknown */
    private String sex;
    /* 年龄 */
    private int age;
    /* 群名片 */
    private String card;
    /* 地区 */
    private String area;
    /* 成员等级 */
    private String level;
    /* 角色：owner、admin、member */
    private String role;
    /* 专属头衔 */
    private String title;
}
