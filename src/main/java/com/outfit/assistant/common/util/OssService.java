package com.outfit.assistant.common.util;

import cn.hutool.core.util.IdUtil;
import com.aliyun.oss.OSS;
import com.aliyun.oss.model.CannedAccessControlList;
import com.aliyun.oss.model.ObjectMetadata;
import com.aliyun.oss.model.PutObjectRequest;
import com.outfit.assistant.common.exception.BusinessException;
import com.outfit.assistant.common.exception.ErrorCode;
import com.outfit.assistant.config.OssConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.net.URL;
import java.util.Date;

/**
 * 阿里云 OSS 文件操作服务
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OssService {

    private final OSS ossClient;
    private final OssConfig ossConfig;

    /**
     * 上传文件
     *
     * @param file     上传的文件
     * @param directory 自定义目录（如 "clothes" / "avatar"）
     * @return 文件的公开访问URL
     */
    public String uploadFile(MultipartFile file, String directory) {
        // 1. 校验文件
        if (file.isEmpty()) {
            throw new BusinessException(ErrorCode.FILE_UPLOAD_FAIL, "文件为空");
        }

        // 2. 生成唯一文件名
        String originalName = file.getOriginalFilename();
        String ext = "";
        if (originalName != null && originalName.contains(".")) {
            ext = originalName.substring(originalName.lastIndexOf("."));
        }
        String fileName = IdUtil.fastSimpleUUID() + ext;

        // 3. 构建OSS路径: {directory}/2025/01/01/uuid.jpg
        String dateDir = java.time.LocalDate.now().toString().replace("-", "/");
        String ossKey = directory + "/" + dateDir + "/" + fileName;

        try (InputStream inputStream = file.getInputStream()) {
            // 4. 设置对象元数据
            ObjectMetadata metadata = new ObjectMetadata();
            metadata.setContentLength(file.getSize());
            metadata.setContentType(file.getContentType());

            // 5. 上传并设置公共读
            PutObjectRequest putRequest = new PutObjectRequest(
                    ossConfig.getBucket(), ossKey, inputStream, metadata);
            ossClient.putObject(putRequest);
            ossClient.setObjectAcl(ossConfig.getBucket(), ossKey,
                    CannedAccessControlList.PublicRead);
            log.info("OSS上传成功: bucket={}, key={}, size={}",
                    ossConfig.getBucket(), ossKey, file.getSize());

            // 6. 返回可访问URL
            return ossConfig.getBaseUrl() + "/" + ossKey;

        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("OSS上传失败: ", e);
            throw new BusinessException(ErrorCode.FILE_UPLOAD_FAIL, "文件上传失败: " + e.getMessage());
        }
    }

    /**
     * 上传字节数组（适用于base64解码后的数据）
     */
    public String uploadBytes(byte[] data, String directory, String fileName) {
        String dateDir = java.time.LocalDate.now().toString().replace("-", "/");
        String ossKey = directory + "/" + dateDir + "/" + fileName;

        try {
            ObjectMetadata metadata = new ObjectMetadata();
            metadata.setContentLength(data.length);

            ossClient.putObject(ossConfig.getBucket(), ossKey,
                    new ByteArrayInputStream(data), metadata);

            String url = ossConfig.getBaseUrl() + "/" + ossKey;
            log.info("OSS字节上传成功: key={}", ossKey);
            return url;
        } catch (Exception e) {
            log.error("OSS字节上传失败: ", e);
            throw new BusinessException(ErrorCode.FILE_UPLOAD_FAIL, "文件上传失败");
        }
    }

    /**
     * 删除文件
     */
    public void deleteFile(String fileUrl) {
        try {
            // 从URL中提取objectKey
            // https://clotheszjn.oss-cn-beijing.aliyuncs.com/clothes/2025/01/01/uuid.jpg
            String baseUrl = ossConfig.getBaseUrl() + "/";
            if (fileUrl != null && fileUrl.startsWith(baseUrl)) {
                String key = fileUrl.substring(baseUrl.length());
                ossClient.deleteObject(ossConfig.getBucket(), key);
                log.info("OSS删除成功: key={}", key);
            }
        } catch (Exception e) {
            log.warn("OSS删除失败: {}", e.getMessage());
        }
    }

    /**
     * 生成签名URL（私有文件访问）
     */
    public String generateSignedUrl(String objectKey, long expirationMillis) {
        Date expiration = new Date(System.currentTimeMillis() + expirationMillis);
        URL url = ossClient.generatePresignedUrl(ossConfig.getBucket(), objectKey, expiration);
        return url.toString();
    }

    /**
     * 获取文件扩展名
     */
    public static String getExtension(String filename) {
        if (filename == null || !filename.contains(".")) return ".jpg";
        return filename.substring(filename.lastIndexOf("."));
    }
}
