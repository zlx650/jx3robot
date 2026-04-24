package cn.weirdsky.jx3.jjcbot.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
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
 * @author Kaj
 * @since 2025-10-11
 */
@Getter
@Setter
@TableName("sys_word_mapping")
public class WordMapping implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 核心词（系统标准词）
     */
    @TableField("core_word")
    private String coreWord;

    /**
     * 同义词（外部输入词）
     */
    @TableField("synonym_word")
    private String synonymWord;

    /**
     * 上下文类型（可选，如模块或类别：server, user, bot）
     */
    @TableField("context_type")
    private String contextType;

    /**
     * 优先级，数值越高优先匹配（解决多义词问题）
     */
    @TableField("priority")
    private Integer priority;

    /**
     * 是否启用：1启用，0禁用
     */
    @TableField("is_enabled")
    private Integer isEnabled;

    /**
     * 修改时间（时间戳，单位：毫秒）
     */
    @TableField("modify_time")
    private Long modifyTime;

    /**
     * 删除状态：0-未删除、1-删除
     */
    @TableField("del_state")
    private Integer delState;

    /**
     * 创建时间（时间戳，单位：毫秒）
     */
    @TableField("create_time")
    private Long createTime;

    /**
     * 删除时间（时间戳，单位：毫秒）
     */
    @TableField("delete_time")
    private Long deleteTime;

    /**
     * 删除备注
     */
    @TableField("delete_remark")
    private String deleteRemark;
}
