package cn.weirdsky.jx3.jjcbot.vo;

import cn.weirdsky.jx3.jjcbot.pojo.GameCharacter;

public class GameCharacterVO extends GameCharacter {

    public GameCharacterVO(GameCharacter gc) {
        super();
        this.setId(gc.getId());
        this.setBindRank(gc.getBindRank());
        this.setGcName(gc.getGcName());
        this.setGcKungfu(gc.getGcKungfu());
        this.setScore(gc.getScore());
        this.setJjcRank(gc.getJjcRank());
        this.setServerCode(gc.getServerCode());
        this.setDefaultGc(gc.getDefaultGc());
    }

    public String getInfo(int index) {
        return String.format("%d. 角色名称: %s   心法: %s   JJC分数: %d   区服: %s",
                index, super.getGcName(), super.getGcKungfu(), super.getJjcRank(), super.getServerCode());
    }
}
