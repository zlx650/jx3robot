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
@TableName("t_team")
public class Team implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 队伍id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

     /**
     * 创建者id
     */
     private long userId;

    /**
     * 群组id
     */
    private long groupId;

    /**
     * 队伍名称
     */
    private String teamName;

    /**
     * 队伍描述
     */
    private String teamDesc;

    /**
     * 队伍类别：22，33，55
     */
    private int category;

    /**
     * 队伍客户端：0-旗舰、1-无界
     */
    private int teamClient;

    /**
     * 当前队伍人数
     */
    private int membersCount;

    /**
     * 队伍人数上限
     */
    private int membersMax;

    /**
     * 求职状态：0-创建、1-组队中、3-取消、4-关闭、9-删除
     */
    private int teamState;

    /**
     * 超时时间
     */
    private long expireTime;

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
