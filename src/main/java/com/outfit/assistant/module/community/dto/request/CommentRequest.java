package com.outfit.assistant.module.community.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "评论请求")
public class CommentRequest {

    @NotBlank(message = "评论内容不能为空")
    @Size(max = 1000, message = "评论不能超过1000字")
    @Schema(description = "评论内容")
    private String content;

    @Schema(description = "回复的目标评论ID（可选）")
    private Long parentId;
}
