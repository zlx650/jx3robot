package cn.weirdsky.jx3.jjcbot.to;

import cn.weirdsky.jx3.jjcbot.pojo.GameCharacter;
import jx3api.api.http.data.role.attribute.RoleAttributeData;
import lombok.Getter;
import lombok.Setter;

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
public class BindGC {
    private boolean code;
    private String  msg;
    private GameCharacter data;
}
