package cn.weirdsky.jx3.jjcbot.consts;

import lombok.Getter;

@Getter
public enum Cached {

    COMMAND("jjcbot:command:"),

    COMMAND_STAGE_2("jjcbot:command:stage2:"),

    SYNONYM_SET_KEY("sys:word:synonyms"),

    COMMAND_SET_KEY("sys:word:command"),

    SCHEDULER_KEY("scheduler:tasks"),

    SCHEDULER_TEMP_KEY("scheduler:temp"),;

    private final String key;

    Cached(String key) {
        this.key = key;
    }

}
