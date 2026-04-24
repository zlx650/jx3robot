package cn.weirdsky.jx3.jjcbot.mapper;

import cn.weirdsky.jx3.jjcbot.dto.ApplicationDTO;
import cn.weirdsky.jx3.jjcbot.pojo.Application;
import cn.weirdsky.jx3.jjcbot.vo.ApplicationVO;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author zhut
 * @since 2025-05-19
 */
public interface ApplicationMapper extends BaseMapper<Application> {

    @Select("""
    SELECT 
        a.*, g.gc_name, g.gc_kungfu, g.score, g.jjc_rank
    FROM t_application a
    LEFT JOIN t_game_character g ON a.gc_id = g.id
    WHERE g.gc_kungfu = #{school}
      AND a.group_id = #{groupId}
      AND a.application_state != 9
      AND g.gc_state != 9
    """)
    List<ApplicationDTO> findApplicationsBySchool(@Param("school") String school, @Param("groupId") Long groupId);

}
