package com.outfit.assistant.module.community.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
@Schema(description = "评论VO")
public class CommentVO {

    private Long id;
    private Long userId;

    @Schema(description = "评论者昵称")
    private String userName;

    @Schema(description = "评论者头像")
    private String userAvatar;

    private String content;
    private Long parentId;

    @Schema(description = "回复目标用户名")
    private String replyToName;

    private LocalDateTime createdAt;
}
