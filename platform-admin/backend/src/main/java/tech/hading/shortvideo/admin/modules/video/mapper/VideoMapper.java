package tech.hading.shortvideo.admin.modules.video.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import tech.hading.shortvideo.admin.modules.video.entity.Video;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/** 视频数据访问层。 */
@Mapper
public interface VideoMapper extends BaseMapper<Video> {

    /** 推荐流：按分类取已发布视频，按热度排序。 */
    @Select("SELECT * FROM videos WHERE status = 3 AND (#{categoryId} IS NULL OR category_id = #{categoryId}) " +
            "ORDER BY (like_count * 2 + favorite_count * 3 + view_count / 10) DESC LIMIT #{limit}")
    List<Video> selectRecommend(@Param("categoryId") Long categoryId, @Param("limit") int limit);

    @Select("SELECT status, COUNT(*) FROM videos GROUP BY status")
    List<java.util.Map<String, Object>> countGroupByStatus();
}
