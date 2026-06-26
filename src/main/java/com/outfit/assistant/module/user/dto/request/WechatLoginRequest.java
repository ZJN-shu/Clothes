package com.outfit.assistant.module.user.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Schema(description = "微信登录请求")
public class WechatLoginRequest {

    @NotBlank(message = "登录凭证不能为空")
    @Schema(description = "微信临时登录凭证code", requiredMode = Schema.RequiredMode.REQUIRED)
    private String code;

    @Schema(description = "用户昵称")
    private String nickname;

    @Schema(description = "用户头像URL")
    private String avatarUrl;

    @Schema(description = "性别: 0-未知 1-男 2-女")
    private Integer gender;
}
