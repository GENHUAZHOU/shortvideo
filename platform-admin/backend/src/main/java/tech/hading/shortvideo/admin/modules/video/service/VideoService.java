package tech.hading.shortvideo.admin.modules.video.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import tech.hading.shortvideo.admin.common.BusinessException;
import tech.hading.shortvideo.admin.common.ErrorCode;
import tech.hading.shortvideo.admin.common.FeedPage;
import tech.hading.shortvideo.admin.common.PageResult;
import tech.hading.shortvideo.admin.infra.storage.MinioService;
import tech.hading.shortvideo.admin.infra.transcode.TranscodeService;
import tech.hading.shortvideo.admin.modules.video.entity.Video;
import tech.hading.shortvideo.admin.modules.video.entity.VideoStatus;
import tech.hading.shortvideo.admin.modules.video.entity.VideoTranscodeTask;
import tech.hading.shortvideo.admin.modules.video.entity.VideoTranscodeTaskStatus;
import tech.hading.shortvideo.admin.modules.video.mapper.VideoMapper;
import tech.hading.shortvideo.admin.modules.video.mapper.VideoTranscodeTaskMapper;
import tech.hading.shortvideo.admin.security.SecurityUser;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** 视频服务：上传、转码任务、发布、审核状态流转、推荐流。 */
@Slf4j
@Service
@RequiredArgsConstructor
public class VideoService extends ServiceImpl<VideoMapper, Video> {

    private final MinioService minioService;
    private final TranscodeService transcodeService;
    private final VideoTranscodeTaskMapper transcodeTaskMapper;

    /** 创作者上传视频：存入 MinIO -> 落库 -> 创建转码任务（mp4 直接记为已完成）。 */
    public Long upload(MultipartFile file, String title, String description,
                       Long categoryId, SecurityUser creator) {
        if (file == null || file.isEmpty()) {
            throw BusinessException.of(ErrorCode.UPLOAD_FAILED, "文件不能为空");
        }
        boolean skipTranscode = isMp4(file);
        String objectName = minioService.upload(file, "videos");

        Video video = new Video();
        video.setCreatorId(creator.getUserId());
        video.setTitle(StringUtils.hasText(title) ? title : file.getOriginalFilename());
        video.setDescription(description);
        video.setCategoryId(categoryId);
        video.setObjectName(objectName);
        video.setCoverUrl(null);
        video.setStatus(VideoStatus.TRANSCODING.getCode());
        video.setTranscodeProgress(skipTranscode ? 100 : 0);
        video.setViewCount(0L);
        video.setLikeCount(0L);
        video.setFavoriteCount(0L);
        video.setCommentCount(0L);
        video.setShareCount(0L);
        save(video);

        // mp4 无需 ffmpeg 转码，但仍保存一条状态为“已完成”的转换记录。
        VideoTranscodeTask task = new VideoTranscodeTask();
        task.setVideoId(video.getId());
        task.setSourceObject(objectName);
        task.setOutputObject(skipTranscode ? objectName : "transcoded/" + video.getId() + ".mp4");
        task.setStatus(skipTranscode
                ? VideoTranscodeTaskStatus.SUCCESS.getCode()
                : VideoTranscodeTaskStatus.QUEUED.getCode());
        task.setProgress(skipTranscode ? 100 : 0);
        task.setCreatedAt(LocalDateTime.now());
        if (skipTranscode) {
            task.setUpdatedAt(LocalDateTime.now());
        }
        transcodeTaskMapper.insert(task);
        log.info("视频上传完成: videoId={}, object={}, skipTranscode={}",
                video.getId(), objectName, skipTranscode);
        return video.getId();
    }

    /** 提交发布：转码成功后由创作者提交进入待审核队列。 */
    public void publish(Long videoId, SecurityUser creator) {
        Video video = requireOwner(videoId, creator);
        if (video.getStatus() != VideoStatus.TRANSCODING.getCode()
                && video.getStatus() != VideoStatus.DRAFT.getCode()
                && video.getStatus() != VideoStatus.REJECTED.getCode()) {
            throw BusinessException.of(ErrorCode.PARAM_ERROR, "当前状态不允许提交发布");
        }
        video.setStatus(VideoStatus.PENDING_REVIEW.getCode());
        updateById(video);
    }

    public PageResult<Video> pageForCreator(long current, long size, Integer status, SecurityUser creator) {
        LambdaQueryWrapper<Video> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Video::getCreatorId, creator.getUserId());
        if (status != null) {
            wrapper.eq(Video::getStatus, status);
        }
        wrapper.orderByDesc(Video::getCreatedAt);
        PageResult<Video> result = PageResult.of(page(new Page<>(current, size), wrapper));
        result.getRecords().forEach(this::fillPlayUrl);
        return result;
    }

    public PageResult<Video> pageForAdmin(long current, long size, Integer status, String keyword) {
        LambdaQueryWrapper<Video> wrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            wrapper.eq(Video::getStatus, status);
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.like(Video::getTitle, keyword);
        }
        wrapper.orderByDesc(Video::getCreatedAt);
        PageResult<Video> result = PageResult.of(page(new Page<>(current, size), wrapper));
        result.getRecords().forEach(this::fillPlayUrl);
        return result;
    }

    public FeedPage<Video> recommend(Long categoryId, int page, int size) {
        int limit = Math.min(Math.max(size, 1), 50);
        long current = Math.max(page, 1);
        long offset = (current - 1) * limit;
        // 多查一条用于判断是否还有下一页
        List<Video> videos = baseMapper.selectRecommend(categoryId, offset, limit + 1);
        boolean hasMore = videos.size() > limit;
        if (hasMore) {
            videos = new ArrayList<>(videos.subList(0, limit));
        }
        videos.forEach(this::fillPlayUrl);
        return FeedPage.of(videos, current, hasMore);
    }

    /** 视频详情：仅已发布视频对外提供播放地址。 */
    public Video detail(Long videoId) {
        Video video = getById(videoId);
        if (video == null) {
            throw BusinessException.of(ErrorCode.VIDEO_NOT_FOUND);
        }
        if (video.getStatus() == VideoStatus.PUBLISHED.getCode()) {
            fillPlayUrl(video);
        }
        return video;
    }

    /** 审核结果写回：审核通过后自动置为已发布。 */
    public void applyAuditResult(Long videoId, boolean passed) {
        Video video = getById(videoId);
        if (video == null) {
            throw BusinessException.of(ErrorCode.VIDEO_NOT_FOUND);
        }
        video.setStatus(passed ? VideoStatus.PUBLISHED.getCode() : VideoStatus.REJECTED.getCode());
        updateById(video);
    }

    public void takeDown(Long videoId) {
        Video video = getById(videoId);
        if (video == null) {
            throw BusinessException.of(ErrorCode.VIDEO_NOT_FOUND);
        }
        video.setStatus(VideoStatus.OFFLINE.getCode());
        updateById(video);
    }

    /** 删除视频及其 MinIO 对象。 */
    public void removeVideo(Long videoId, SecurityUser user) {
        Video video = requireOwner(videoId, user);
        if (StringUtils.hasText(video.getObjectName())) {
            minioService.remove(video.getObjectName());
        }
        removeById(videoId);
    }

    /** play_url 不落库，读取时按原始对象名生成可播放地址。 */
    private void fillPlayUrl(Video video) {
        if (video != null && !StringUtils.hasText(video.getPlayUrl())
                && StringUtils.hasText(video.getObjectName())) {
            video.setPlayUrl(minioService.publicUrl(video.getObjectName()));
        }
    }

    /** mp4 可直接播放/发布，无需调用 ffmpeg 转码。 */
    private boolean isMp4(MultipartFile file) {
        String filename = file.getOriginalFilename();
        if (StringUtils.hasText(filename) && filename.toLowerCase(Locale.ROOT).endsWith(".mp4")) {
            return true;
        }
        return "video/mp4".equalsIgnoreCase(file.getContentType());
    }

    private Video requireOwner(Long videoId, SecurityUser user) {
        Video video = getById(videoId);
        if (video == null) {
            throw BusinessException.of(ErrorCode.VIDEO_NOT_FOUND);
        }
        boolean isAdmin = user.getRoles().stream().anyMatch(r -> r.contains("ADMIN"));
        if (!isAdmin && !video.getCreatorId().equals(user.getUserId())) {
            throw BusinessException.of(ErrorCode.FORBIDDEN);
        }
        return video;
    }
}
