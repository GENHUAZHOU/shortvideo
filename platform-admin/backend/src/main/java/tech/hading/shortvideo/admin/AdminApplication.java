package tech.hading.shortvideo.admin;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * 短视频平台后端启动类。
 * <p>
 * MapperScan 统一扫描所有模块的 mapper 包；EnableAsync 支撑转码等异步任务；
 * EnableCaching 配合 Redis 缓存热点视频与分类数据。
 * </p>
 */
@SpringBootApplication
@MapperScan(basePackages = "tech.hading.shortvideo.admin.modules.**.mapper")
@EnableAsync
@EnableCaching
public class AdminApplication {

    public static void main(String[] args) {
        SpringApplication.run(AdminApplication.class, args);
    }
}
