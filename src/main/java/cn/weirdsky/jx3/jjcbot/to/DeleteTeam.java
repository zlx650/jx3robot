package cn.weirdsky.jx3.jjcbot.to;

import cn.weirdsky.jx3.jjcbot.pojo.GameCharacter;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * <p>
 *
 * </p>
 *
 * @author Kaj
 * @since 2025-06-03
 */
@Getter
@Setter
public class DeleteTeam {
    private boolean code;
    private String msg;
    private List<GameCharacter> data;
}
