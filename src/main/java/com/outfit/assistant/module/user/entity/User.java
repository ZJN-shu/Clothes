package com.outfit.assistant.module.user.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("user")
public class User {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 用户名（用于网页端登录） */
    private String username;

    /** 密码（BCrypt加密） */
    private String password;

    /** 登录类型: web-网页端  wechat-微信小程序 */
    private String loginType;

    /** 微信openId */
    private String openId;

    /** 微信unionId */
    private String unionId;

    /** 昵称 */
    private String nickname;

    /** 头像URL */
    private String avatarUrl;

    /** 手机号 */
    private String phone;

    /** 性别: 0-未知 1-男 2-女 */
    private Integer gender;

    /** 所在城市 */
    private String city;

    /** 用户状态: 0-正常 1-禁用 */
    private Integer status;

    /** 最后登录时间 */
    private LocalDateTime lastLoginTime;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;

    @TableLogic
    private Integer deleted;
}
