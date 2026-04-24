package cn.weirdsky.jx3.jjcbot.vo;

import cn.weirdsky.jx3.jjcbot.pojo.GameCharacter;
import cn.weirdsky.jx3.jjcbot.pojo.Team;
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
public class TeamVO extends Team {

    /**
     * 游戏角色
     */
    private List<GameCharacter> GCs;

    public TeamVO(Team team) {
        super();
        this.setId(team.getId());
        this.setUserId(team.getUserId());
        this.setGroupId(team.getGroupId());
        this.setTeamName(team.getTeamName());
        this.setTeamDesc(team.getTeamDesc());
        this.setCategory(team.getCategory());
        this.setMembersCount(team.getMembersCount());
        this.setMembersMax(team.getMembersMax());
        this.setTeamState(team.getTeamState());
        this.setExpireTime(team.getExpireTime());
        this.setCreateTime(team.getCreateTime());
        this.setModifyTime(team.getModifyTime());
        this.setRemark(team.getRemark());
        this.setDeleteTime(team.getDeleteTime());
        this.setDeleteRemark(team.getDeleteRemark());
        this.setTeamClient(team.getTeamClient());
    }
}
