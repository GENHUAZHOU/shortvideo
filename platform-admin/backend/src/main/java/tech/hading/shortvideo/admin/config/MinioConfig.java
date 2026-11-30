package tech.hading.shortvideo.admin.config;

import io.minio.MinioClient;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.constraints.NotBlank;

/** MinIO 配置，属性前缀 minio。 */
@Data
@Validated
@Configuration
@ConfigurationProperties(prefix = "minio")
public class MinioConfig {

    @NotBlank
    private String endpoint;

    @NotBlank
    private String accessKey;

    @NotBlank
    private String secretKey;

    @NotBlank
    private String bucket;

    /** 对外访问 Domain（Nginx 视频代理地址），用于拼接播放地址。 */
    private String publicDomain = "";

    @Bean
    public MinioClient minioClient() {
        return MinioClient.builder()
                .endpoint(endpoint)
                .credentials(accessKey, secretKey)
                .build();
    }
}
