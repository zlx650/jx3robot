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
 * @since 2025-10-14
 */
@Setter
@Getter
public class RecommendVO extends ApplicationVO{

    private long userId;

    public RecommendVO() {
    }

    public RecommendVO(Application app) {
        super(app);
    }

    @Override
    public String toString() {
        return String.format("编号：%d 名称：%s 心法：%s，竞技场分数：%d",
                this.getId(),
                this.getGcName(),
                this.getGcKungfu(),
                this.getJjcRank());
    }

}
