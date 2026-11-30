package tech.hading.shortvideo.admin.modules.user.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.time.LocalDateTime;

/** 平台用户（管理端账号、创作者、普通观众共用一张表，通过 role 区分）。 */
@Data
@TableName("users")
public class User {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String username;

    @JsonIgnore
    @TableField("password_hash")
    private String passwordHash;

    private String nickname;
    private String avatar;
    private String phone;
    private String email;

    /** 角色标识，多个用英文逗号分隔：ADMIN,CREATOR,USER。 */
    private String role;

    /** 1-正常 0-禁用。 */
    private Integer status;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
