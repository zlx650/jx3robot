package cn.weirdsky.jx3.jjcbot.service.impl;

import cn.weirdsky.jx3.jjcbot.mapper.GroupMapper;
import cn.weirdsky.jx3.jjcbot.pojo.Group;
import cn.weirdsky.jx3.jjcbot.service.IGroupService;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author zhut
 * @since 2025-05-19
 */
@Service
public class GroupServiceImpl implements IGroupService {

    @Resource
    private GroupMapper groupMapper;

    @Override
    public String[] getGroupList() {
        QueryWrapper<Group> objectQueryWrapper = new QueryWrapper<>();
        long now = System.currentTimeMillis() / 1000;
        objectQueryWrapper.eq("group_type", 1)
                .eq("group_state", 1)
                .le("valid_begin_time", now)
                .ge("valid_end_time", now);
        List<Group> groups = groupMapper.selectList(objectQueryWrapper);
        return groups.stream()
                .map(Group::getOutGroupId)
                .toArray(String[]::new);
    }
}
