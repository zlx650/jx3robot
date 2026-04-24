package cn.weirdsky.jx3.jjcbot.mapper;

import cn.weirdsky.jx3.jjcbot.pojo.WordMapping;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author Kaj
 * @since 2025-10-11
 */
public interface WordMappingMapper extends BaseMapper<WordMapping> {
    @Select("""
        SELECT core_word 
        FROM sys_word_mapping 
        WHERE synonym_word = #{word}
          AND (context_type = #{context} OR context_type IS NULL)
          AND is_enabled = 1
        ORDER BY priority DESC
    """)
    List<String> findCoreWord(@Param("word") String word, @Param("context") String context);

    @Select("""
        SELECT core_word 
        FROM sys_word_mapping 
        WHERE synonym_word = #{word}
          AND (context_type = #{context} OR context_type IS NULL)
          AND is_enabled = 1
        ORDER BY priority DESC
        LIMIT 1
    """)
    String findOneCoreWord(@Param("word") String word, @Param("context") String context);

}
