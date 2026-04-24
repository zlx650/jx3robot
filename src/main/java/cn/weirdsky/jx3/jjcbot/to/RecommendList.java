package cn.weirdsky.jx3.jjcbot.to;

import cn.weirdsky.jx3.jjcbot.vo.RecommendVO;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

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
public class RecommendList {
    private boolean code;
    private String msg;
    private List<RecommendVO> data;
}
