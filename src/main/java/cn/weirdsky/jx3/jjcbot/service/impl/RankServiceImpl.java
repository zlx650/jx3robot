package cn.weirdsky.jx3.jjcbot.service.impl;

import cn.weirdsky.jx3.jjcbot.config.JJCBotConfig;
import cn.weirdsky.jx3.jjcbot.consts.HttpStatus;
import cn.weirdsky.jx3.jjcbot.service.IRankService;
import cn.weirdsky.jx3.jjcbot.to.GetRank;
import jakarta.annotation.Resource;
import jx3api.api.http.ApiService;
import jx3api.api.http.BaseResult;
import jx3api.api.http.data.member.recruit.MemberRecruitData;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author zhut
 * @author Kaj
 * @since 2025-05-19
 */
@Service
public class RankServiceImpl implements IRankService {

    @Resource
    private ApiService apiService;

    @Resource
    private JJCBotConfig jjcBotConfig;


    @Override
    public GetRank GetRankList() {
        GetRank getRank = new GetRank();
        getRank.setCode(false);
        MemberRecruitData memberRecruitData = GetMemberRecruitData(null, 0);
        if (memberRecruitData == null) {
            return getRank;
        }
        getRank = RankListCommon(memberRecruitData);
        return getRank;
    }

    @Override
    public GetRank GetRankList(String server) {
        GetRank getRank = new GetRank();
        MemberRecruitData memberRecruitData = GetMemberRecruitData(server, 0);
        if (memberRecruitData == null) {
            return getRank;
        }
        getRank = RankListCommon(memberRecruitData);
        return getRank;
    }

    @Override
    public GetRank GetRankList(String server, int rankMode) {
        GetRank getRank = new GetRank();
        getRank.setCode(false);
        MemberRecruitData memberRecruitData = GetMemberRecruitData(server, rankMode);
        if (memberRecruitData == null) {
            return getRank;
        }
        getRank = RankListCommon(memberRecruitData);
        return getRank;
    }

    private GetRank RankListCommon(MemberRecruitData memberRecruitData) {
        GetRank getRank = new GetRank();
        getRank.setCode(true);
        getRank.setMsg("获取招募成功");
        getRank.setData(memberRecruitData);
        return getRank;
    }

    private MemberRecruitData GetMemberRecruitData(String server, int rankMode) {
        MemberRecruitData memberRecruit = null;
        if (server == null) {
            server = jjcBotConfig.defaultServer;
        }
        String keyword;
        if (rankMode == 33) {
            keyword = "名剑大会常规赛" + "3对3";
        } else if (rankMode == 22) {
            keyword = "名剑大会常规赛" + "2对2";
        } else if (rankMode == 55) {
            keyword = "名剑大会常规赛" + "5对5";
        } else {
            keyword = "名剑大会常规赛";
        }
        BaseResult<MemberRecruitData> baseResult = apiService.memberRecruit(server, keyword, 1);
        if (baseResult.getCode() == HttpStatus.SUCCESS) {
            memberRecruit = baseResult.getData();
        }
        return memberRecruit;

    }
}
