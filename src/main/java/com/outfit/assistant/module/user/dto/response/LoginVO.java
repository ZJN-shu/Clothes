package com.outfit.assistant.module.user.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@Schema(description = "登录响应")
public class LoginVO {

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "accessToken")
    private String token;

    @Schema(description = "token过期时间(秒)")
    private Long expireIn;

    @Schema(description = "是否新用户")
    private Boolean isNewUser;
}
