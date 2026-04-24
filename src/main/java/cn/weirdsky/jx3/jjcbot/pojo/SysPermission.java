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
@Setter
@Getter
@TableName("sys_permission")
public class SysPermission implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 权限id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 上级id
     */
    private int parentId;

    /**
     * 权限名称
     */
    private String permName;

    /**
     * 对应路由
     */
    private String path;

    /**
     * 对应组件
     */
    private String component;

    /**
     * 权限标识
     */
    private String permMark;

    /**
     * 图标
     */
    private String icon;

    /**
     * 排序
     */
    private int sort;

    /**
     * 权限状态：0-创建、1-启用、2-禁用、9-删除
     */
    private int permState;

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
