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
 * @author Kaj
 * @since 2025-10-15
 */
@Getter
@Setter
@TableName("t_scheduled_task")
public class SysScheduler implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;
    /**
     * 任务id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 任务唯一编码（英文标识，用于Redis和系统识别）
     */
    private String taskCode;

    /**
     * 任务名称（便于管理）
     */
    private String taskName;

    /**
     * Spring组件名称（BeanName或Service名称）
     */
    private String componentName;

    /**
     * 任务参数（JSON格式）
     */
    private String taskParams;

    /**
     * 执行间隔（秒）
     */
    private Integer intervalSeconds;

    /**
     * 允许执行的星期（以逗号分隔：MONDAY,THURSDAY）
     */
    private String validDays;

    /**
     * 每日激活开始时间（如08:00，可为空）
     */
    private String activeStartTime;

    /**
     * 每日激活结束时间（如23:00，可为空）
     */
    private String activeEndTime;

    /**
     * 可选cron表达式（比interval更灵活）
     */
    private String cronExpr;

    /**
     * 任务状态：0-禁用，1-启用
     */
    private Integer taskState;

    /**
     * 任务类型：1-周期执行，2-临时执行
     */
    private Integer taskType;

    /**
     * 上次执行时间（时间戳）
     */
    private Long lastExecuteTime;

    /**
     * 下次计划执行时间（时间戳）
     */
    private Long nextExecuteTime;

    /**
     * 备注信息（任务说明等）
     */
    private String remark;

    /**
     * 创建时间（时间戳）
     */
    private Long createTime;

    /**
     * 修改时间（时间戳）
     */
    private Long modifyTime;

    /**
     * 删除时间（时间戳）
     */
    private Long deleteTime;

    /**
     * 删除状态：0-未删除，1-已删除
     */
    private Integer delState;

}
