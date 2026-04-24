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
@TableName("sys_user")
public class SysUser implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 系统用户id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 账户
     */
    private String account;

    /**
     * 头像
     */
    private String avatar;

    /**
     * 登录密码
     */
    private String passwd;

    /**
     * 邮箱
     */
    private String email;

    /**
     * 手机
     */
    private String phone;

    /**
     * 用户状态：0-创建、1-启用、2-禁用、9-删除
     */
    private int userState;

    /**
     * 创建时间
     */
    private long createTime;

    /**
     * 上次登录时间
     */
    private long lastLoginTime;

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
