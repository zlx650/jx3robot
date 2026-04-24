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
@TableName("sys_role_perm")
public class SysRolePerm implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 关联id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 角色id
     */
    private int roleId;

    /**
     * 权限id
     */
    private int permId;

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
