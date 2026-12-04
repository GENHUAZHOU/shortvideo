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

    /** 推荐流：按分类取已发布视频，按热度排序，并带上创作者展示信息，支持 offset 分页。 */
    @Select({
            "<script>",
            "SELECT v.*, u.nickname AS creator_name, u.avatar AS creator_avatar",
            "FROM videos v LEFT JOIN users u ON u.id = v.creator_id",
            "WHERE v.status = 3",
            "<if test='categoryId != null'> AND v.category_id = #{categoryId} </if>",
            "ORDER BY (v.like_count * 2 + v.favorite_count * 3 + v.view_count / 10) DESC",
            "LIMIT #{limit} OFFSET #{offset}",
            "</script>"
    })
    List<Video> selectRecommend(@Param("categoryId") Long categoryId,
                                @Param("offset") long offset,
                                @Param("limit") int limit);

    @Select("SELECT status, COUNT(*) FROM videos GROUP BY status")
    List<java.util.Map<String, Object>> countGroupByStatus();
}
