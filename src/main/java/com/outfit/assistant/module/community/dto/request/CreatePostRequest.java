package com.outfit.assistant.module.community.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "发布帖子请求")
public class CreatePostRequest {

    @NotBlank(message = "标题不能为空")
    @Size(max = 200, message = "标题不能超过200字")
    @Schema(description = "标题", example = "今日通勤穿搭分享")
    private String title;

    @Schema(description = "正文")
    private String content;

    @Schema(description = "图片URL列表")
    private List<String> images;

    @Schema(description = "标签", example = "[\"通勤\",\"简约\"]")
    private List<String> tags;
}
