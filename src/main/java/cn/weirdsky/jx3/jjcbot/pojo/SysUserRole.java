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
 * @since 2025-05-26
 */
@Getter
@Setter
@TableName("sys_user_role")
public class SysUserRole implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 关联id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 用户id
     */
    private int userId;

    /**
     * 角色id
     */
    private int roleId;

    /**
     * 删除状态：0-未删除、1-删除
     */
    private int delState;

    /**
     * 创建时间
     */
    private Long createTime;

    /**
     * 删除时间
     */
    private Long deleteTime;

    /**
     * 删除备注
     */
    private String deleteRemark;

}
