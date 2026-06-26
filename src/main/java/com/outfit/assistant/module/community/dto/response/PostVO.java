package com.outfit.assistant.module.community.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@Schema(description = "帖子VO")
public class PostVO {

    private Long id;
    private Long userId;

    @Schema(description = "作者昵称")
    private String authorName;

    @Schema(description = "作者头像")
    private String authorAvatar;

    private String title;
    private String content;

    @Schema(description = "图片列表")
    private List<String> images;

    @Schema(description = "标签列表")
    private List<String> tags;

    private Integer viewCount;
    private Integer likeCount;
    private Integer commentCount;
    private Integer favoriteCount;

    @Schema(description = "当前用户是否已点赞")
    private Boolean liked;

    @Schema(description = "当前用户是否已收藏")
    private Boolean favorited;

    private LocalDateTime createdAt;
}
