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
 * @since 2025-05-19
 */
@Setter
@Getter
@TableName("t_group")
public class Group implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 群id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 群号
     */
    private String outGroupId;

    /**
     * 群类别：1-qq群
     */
    private int groupType;

    /**
     * 群状态：0-创建、1-启用、2-禁用、7-封禁、9-删除
     */
    private int groupState;

    /**
     * 有效期开始时间
     */
    private long validBeginTime;

    /**
     * 有效期结束时间
     */
    private long validEndTime;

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
