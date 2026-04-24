package cn.weirdsky.jx3.jjcbot.vo;

import cn.weirdsky.jx3.jjcbot.pojo.Application;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * <p>
 *
 * </p>
 *
 * @author Kaj
 * @since 2025-05-19
 */
@Setter
@Getter
@NoArgsConstructor
public class ApplicationVO extends Application {

    /**
     * 角色名称
     */
    private String gcName;

    /**
     * 角色门派
     */
    private String gcKungfu;

    /**
     * 装分
     */
    private int score;

    /**
     * JJC分数
     */
    private int jjcRank;

    /**
     * 展示名（优先群昵称，其次QQ号）
     */
    private String displayName;

    public ApplicationVO(Application app) {
        super();
        this.setId(app.getId());
        this.setApplicationMode(app.getApplicationMode());
        this.setApplicationDesc(app.getApplicationDesc());
        this.setGroupId(app.getGroupId());
        this.setUserId(app.getUserId());
        this.setGcId(app.getGcId());
        this.setServerCode(app.getServerCode());
        this.setApplicationState(app.getApplicationState());
        this.setExpireTime(app.getExpireTime());
        this.setCreateTime(app.getCreateTime());
        this.setModifyTime(app.getModifyTime());
        this.setDeleteTime(app.getDeleteTime());
        this.setRemark(app.getRemark());
        this.setDeleteRemark(app.getDeleteRemark());
    }
}
