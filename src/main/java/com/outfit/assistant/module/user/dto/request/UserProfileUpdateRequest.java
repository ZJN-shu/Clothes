package com.outfit.assistant.module.user.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "用户信息更新请求")
public class UserProfileUpdateRequest {

    @Size(max = 50, message = "昵称长度不能超过50")
    @Schema(description = "用户昵称")
    private String nickname;

    @Schema(description = "头像URL")
    private String avatarUrl;

    @Size(max = 20, message = "手机号长度不能超过20")
    @Schema(description = "手机号")
    private String phone;

    @Schema(description = "性别: 0-未知 1-男 2-女")
    private Integer gender;

    @Size(max = 50, message = "城市名长度不能超过50")
    @Schema(description = "所在城市")
    private String city;
}
