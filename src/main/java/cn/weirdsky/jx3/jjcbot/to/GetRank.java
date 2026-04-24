package cn.weirdsky.jx3.jjcbot.to;

import jx3api.api.http.data.member.recruit.MemberRecruitData;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class GetRank {

    private boolean code;
    private String msg;
    private MemberRecruitData data;
}
