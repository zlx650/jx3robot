package cn.weirdsky.jx3.jjcbot.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

import java.awt.*;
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
@TableName("t_command")
public class Command implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 指令id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 指令名称
     */
    private String cmdName;

    /**
     * 触发符
     */
    private String triggerWord;

    /**
     * 参数数量
     */
    private int paramCount;

    /**
     * 权限要求：0-无、1-群友、2-管理员、4-群主
     */
    private int cmdPerm;

    /**
     * 绑定模板
     */
    private String bindTemplate;

    /**
     * 示例
     */
    private String examples;

    /**
     * 返回结果：当前统一文本回复，历史值2兼容保留
     */
    private int outputType;

    /**
     * 步骤：1-一段命令、2-二段命令
     */
    private int stage;

    /**
     * 指令状态：0-创建、1-启用、2-禁用、9-删除
     */
    private int cmdState;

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
