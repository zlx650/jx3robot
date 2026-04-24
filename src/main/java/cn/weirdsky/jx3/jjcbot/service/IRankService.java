package cn.weirdsky.jx3.jjcbot.service;

import cn.weirdsky.jx3.jjcbot.to.GetRank;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author zhut
 * @author Kaj
 * @since 2025-05-19
 */
public interface IRankService {

    GetRank GetRankList();

    GetRank GetRankList(String server);

    GetRank GetRankList(String server, int rankMode);
}
