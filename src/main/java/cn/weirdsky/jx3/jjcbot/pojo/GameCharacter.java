package cn.weirdsky.jx3.jjcbot.pojo;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

import java.io.Serial;
import java.io.Serializable;

/**
 * <p>
 *
 * </p>
 *
 * @author zhut
 * @author Kaj
 * @since 2025-05-19
 */
@Setter
@Getter
@TableName("t_game_character")
public class GameCharacter implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 绑定id
     */
    @TableId("id")
    private Integer id;
    /**
     * 绑定列表排名
     */
    private int bindRank;
    /**
     * 游戏角色uid
     */
    private String uid;

    /**
     * 角色名称
     */
    private String gcName;

    /**
     * 角色门派
     */
    private String gcKungfu;

    /**
     * 装分
     */
    private int score;

    /**
     * JJC分数
     */
    private int jjcRank;

    /**
     * 群id
     */
    private long groupId;

    /**
     * 用户id
     */
    private long userId;

    /**
     * 服务器编码
     */
    private String serverCode;

    /**
     * 角色状态：0-创建、1-启用、2-禁用、9-删除
     */
    private int gcState;

    /**
     * 默认角色：0-否、1-是
     */
    private int defaultGc;
    /**
     * 创建时间
     */
    private long createTime;

    /**
     * 修改时间
     */
    private long modifyTime;

    /**
     * 删除时间
     */
    private long deleteTime;

    /**
     * 备注
     */
    private String remark;

    /**
     * 删除备注
     */
    private String deleteRemark;
}
