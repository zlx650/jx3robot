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
@Getter
@Setter
@TableName("t_user")
public class User implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 用户id
     */
    private String outUserId;

    /**
     * 用户类别：1-qq用户
     */
    private int userType;

    /**
     * 群id
     */
    private int groupId;

    /**
     * 联系方式
     */
    private String contactInfo;

    /**
     * 群状态：0-创建、1-启用、2-禁用、7-封禁、9-删除
     */
    private int userState;

    /**
     * 角色标签多选，存储二进制和：1-新手练习、2-猛猛上分、4-娱乐不压力、8-我爱打55、16-随时来找我、32-牛马只能晚上和周末竞技
     */
    private int tagList;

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
