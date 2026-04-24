package cn.weirdsky.jx3.jjcbot.dto;

import cn.weirdsky.jx3.jjcbot.pojo.Application;
import lombok.Getter;
import lombok.Setter;

/**
 * <p>
 *
 * </p>
 *
 * @author Kaj
 * @since 2025-10-14
 */
@Getter
@Setter
public class ApplicationDTO extends Application {

    private String gcName;
    private String gcKungfu;
    private int score;
    private int jjcRank;
}
