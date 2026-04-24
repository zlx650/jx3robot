package cn.weirdsky.jx3.jjcbot.to;

import cn.weirdsky.jx3.jjcbot.pojo.GameCharacter;
import cn.weirdsky.jx3.jjcbot.vo.GameCharacterVO;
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
public class GetGameCharacter {
    private boolean code;
    private String msg;
    private List<GameCharacterVO> data;
}
