package cn.weirdsky.jx3.jjcbot.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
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
@Getter
@Setter
@TableName("t_team_game_character")
public class TeamGameCharacter implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 关联id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 队伍id
     */
    private int teamId;

    /**
     * GC表ID
     */
    private int gcId;

    /**
     * 删除状态：0-未删除、1-删除
     */
    private int delState;

    /**
     * 创建时间
     */
    private long createTime;

    /**
     * 删除时间
     */
    private long deleteTime;

    /**
     * 删除备注
     */
    private String deleteRemark;

}
