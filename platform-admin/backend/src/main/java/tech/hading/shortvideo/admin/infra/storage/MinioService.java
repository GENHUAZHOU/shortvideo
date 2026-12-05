package tech.hading.shortvideo.admin.infra.storage;

import tech.hading.shortvideo.admin.common.BusinessException;
import tech.hading.shortvideo.admin.common.ErrorCode;
import tech.hading.shortvideo.admin.config.MinioConfig;
import io.minio.BucketExistsArgs;
import io.minio.GetPresignedObjectUrlArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.RemoveObjectArgs;
import io.minio.SetBucketPolicyArgs;
import io.minio.http.Method;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.net.URI;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * MinIO 对象存储封装：自动建桶、上传、预签名播放地址、删除。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MinioService {

    private final MinioClient minioClient;
    private final MinioConfig minioConfig;

    @PostConstruct
    public void initBucket() {
        try {
            boolean exists = minioClient.bucketExists(
                    BucketExistsArgs.builder().bucket(minioConfig.getBucket()).build());
            if (!exists) {
                minioClient.makeBucket(MakeBucketArgs.builder().bucket(minioConfig.getBucket()).build());
                log.info("MinIO 桶已创建: {}", minioConfig.getBucket());
            }
            minioClient.setBucketPolicy(SetBucketPolicyArgs.builder()
                    .bucket(minioConfig.getBucket())
                    .config(publicReadPolicy())
                    .build());
            log.info("MinIO 视频对象已开放匿名读取: bucket={}", minioConfig.getBucket());
        } catch (Exception e) {
            log.error("初始化 MinIO 桶失败", e);
        }
    }

    /** 浏览器 video 标签不带签名，需允许匿名读取视频对象。 */
    private String publicReadPolicy() {
        String bucket = minioConfig.getBucket();
        return "{\"Version\":\"2012-10-17\",\"Statement\":[{" +
                "\"Effect\":\"Allow\",\"Principal\":{\"AWS\":[\"*\"]}," +
                "\"Action\":\"s3:GetObject\"," +
                "\"Resource\":[\"arn:aws:s3:::" + bucket + "/videos/*\"," +
                "\"arn:aws:s3:::" + bucket + "/transcoded/*\"]}]}";
    }

    /** 上传文件，返回对象名（objectName）。 */
    public String upload(MultipartFile file, String prefix) {
        String objectName = prefix + "/" + java.time.LocalDate.now()
                + "/" + UUID.randomUUID().toString().replace("-", "")
                + "-" + sanitize(file.getOriginalFilename());
        try (InputStream in = file.getInputStream()) {
            minioClient.putObject(PutObjectArgs.builder()
                    .bucket(minioConfig.getBucket())
                    .object(objectName)
                    .stream(in, file.getSize(), -1)
                    .contentType(file.getContentType())
                    .build());
            return objectName;
        } catch (Exception e) {
            log.error("上传文件到 MinIO 失败: {}", objectName, e);
            throw BusinessException.of(ErrorCode.UPLOAD_FAILED);
        }
    }

    /** 生成 2 小时有效的预签名播放/下载地址。 */
    public String presignedUrl(String objectName) {
        try {
            return minioClient.getPresignedObjectUrl(GetPresignedObjectUrlArgs.builder()
                    .method(Method.GET)
                    .bucket(minioConfig.getBucket())
                    .object(objectName)
                    .expiry(2, TimeUnit.HOURS)
                    .build());
        } catch (Exception e) {
            log.error("生成预签名地址失败: {}", objectName, e);
            throw BusinessException.of(ErrorCode.REMOTE_ERROR, "生成播放地址失败");
        }
    }

    /** 对外播放地址：MinIO 直连用桶路径，其他域名走 Nginx 的 /video/ 代理。 */
    public String publicUrl(String objectName) {
        String domain = minioConfig.getPublicDomain();
        if (domain == null || domain.isBlank()) {
            return presignedUrl(objectName);
        }
        String base = domain.replaceAll("/+$", "");
        if (base.startsWith("/")) {
            return base + "/" + objectName;
        }
        if (base.endsWith("/video")) {
            base = base.substring(0, base.length() - "/video".length());
        }
        String bucket = minioConfig.getBucket();
        if (sameOrigin(base, minioConfig.getEndpoint()) && base.endsWith("/" + bucket)) {
            base = base.substring(0, base.length() - bucket.length() - 1);
        }
        if (sameOrigin(base, minioConfig.getEndpoint())) {
            return base + "/" + bucket + "/" + objectName;
        }
        return base + "/" + bucket + "/" + objectName;
    }

    private boolean sameOrigin(String left, String right) {
        try {
            URI a = URI.create(left);
            URI b = URI.create(right);
            return Objects.equals(a.getHost(), b.getHost()) && portOf(a) == portOf(b);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    private int portOf(URI uri) {
        if (uri.getPort() > 0) {
            return uri.getPort();
        }
        return "https".equalsIgnoreCase(uri.getScheme()) ? 443 : 80;
    }

    public void remove(String objectName) {
        try {
            minioClient.removeObject(RemoveObjectArgs.builder()
                    .bucket(minioConfig.getBucket())
                    .object(objectName)
                    .build());
        } catch (Exception e) {
            log.error("删除 MinIO 对象失败: {}", objectName, e);
            throw BusinessException.of(ErrorCode.REMOTE_ERROR, "删除文件失败");
        }
    }

    private String sanitize(String filename) {
        if (filename == null || filename.isBlank()) {
            return "file";
        }
        return filename.replaceAll("[^a-zA-Z0-9._-]", "_");
    }
}
