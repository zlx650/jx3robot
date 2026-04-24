package cn.weirdsky.jx3.jjcbot.ws.model;

import com.alibaba.fastjson2.annotation.JSONField;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class QQMessageData {
    private String qq;
    private String name;

    private String text;

    private String file;
    private Integer subType;
    private String url;
    @JSONField(name = "file_size")
    private String fileSize;
}
