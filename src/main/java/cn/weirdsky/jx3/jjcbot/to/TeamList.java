package cn.weirdsky.jx3.jjcbot.to;


import cn.weirdsky.jx3.jjcbot.vo.TeamVO;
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
@Getter
@Setter
public class TeamList {

    private boolean code;

    private String msg;

    private List<TeamVO> data;

}
