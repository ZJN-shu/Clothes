package com.outfit.assistant.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * 阿里云 OSS 配置
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "aliyun.oss")
public class OssConfig {

    private String endpoint;
    private String bucket;
    private String accessKeyId;
    private String accessKeySecret;

    /** 获取文件访问基础URL */
    public String getBaseUrl() {
        return "https://" + bucket + "." + endpoint;
    }

    /** 文件上传路径前缀（按日期分目录） */
    public String getUploadPath(String filename) {
        String dateDir = java.time.LocalDate.now().toString().replace("-", "/");
        return "clothes/" + dateDir + "/" + filename;
    }
}
