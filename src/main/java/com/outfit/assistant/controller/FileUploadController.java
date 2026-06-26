package com.outfit.assistant.controller;

import com.outfit.assistant.common.result.Result;
import com.outfit.assistant.common.util.OssService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * 文件上传控制器
 * 支持图片上传到阿里云OSS
 */
@Tag(name = "文件上传")
@RestController
@RequestMapping("/upload")
@RequiredArgsConstructor
public class FileUploadController {

    private final OssService ossService;

    @Operation(summary = "上传图片（衣物/头像等）")
    @PostMapping(value = "/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Result<UploadVO> uploadImage(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "type", defaultValue = "clothes") String type) {

        // 校验文件类型
        String contentType = file.getContentType();
        if (contentType != null && !contentType.startsWith("image/")) {
            return Result.error(400, "仅支持图片文件");
        }

        // 校验文件大小 (10MB)
        if (file.getSize() > 10 * 1024 * 1024) {
            return Result.error(400, "文件大小不能超过10MB");
        }

        String url = ossService.uploadFile(file, type);
        return Result.success(new UploadVO(url, file.getOriginalFilename()));
    }

    @Operation(summary = "删除图片")
    @DeleteMapping("/image")
    public Result<Void> deleteImage(@RequestParam String url) {
        ossService.deleteFile(url);
        return Result.success();
    }

    @lombok.Data
    @lombok.AllArgsConstructor
    public static class UploadVO {
        private String url;
        private String originalName;
    }
}
