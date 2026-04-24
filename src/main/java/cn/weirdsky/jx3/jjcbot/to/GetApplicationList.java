package cn.weirdsky.jx3.jjcbot.to;

import cn.weirdsky.jx3.jjcbot.vo.ApplicationVO;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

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
public class GetApplicationList {
    private boolean code;
    private String msg;
    private List<ApplicationVO> data;
}
