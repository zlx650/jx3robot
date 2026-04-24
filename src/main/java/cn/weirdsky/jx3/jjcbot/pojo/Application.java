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
@TableName("t_application")
public class Application implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 求职id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 求职类别：1-22，2-33，3-55
     */
    private int applicationMode;

    /**
     * 求职描述
     */
    private String applicationDesc;

    /**
     * 群id
     */
    private long groupId;

    /**
     * 申请人QQ
     */
    private long userId;

    /**
     * GC表ID
     */
    private int gcId;

    /**
     * 服务器编码
     */
    private String serverCode;

    /**
     * 求职状态：0-创建、1-求职中、3-取消、4-关闭、9-删除
     */
    private int applicationState;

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
