package tech.hading.shortvideo.admin.modules.video.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import tech.hading.shortvideo.admin.modules.video.entity.VideoTranscodeTask;
import org.apache.ibatis.annotations.Mapper;

/** 转码任务数据访问层。 */
@Mapper
public interface VideoTranscodeTaskMapper extends BaseMapper<VideoTranscodeTask> {
}
