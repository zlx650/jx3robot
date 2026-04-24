package cn.weirdsky.jx3.jjcbot.component;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Map;

/**
 * CQ码
 */
@Getter
@Setter
@AllArgsConstructor
public class CQ {

    private String type;
    private Map<String, String> data;

}
