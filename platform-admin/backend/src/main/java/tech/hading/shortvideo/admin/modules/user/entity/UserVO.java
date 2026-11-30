package tech.hading.shortvideo.admin.modules.user.entity;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/** 用户视图对象，不含密码等敏感字段。 */
@Data
public class UserVO {

    private Long id;
    private String username;
    private String nickname;
    private String avatar;
    private String phone;
    private String email;
    private List<String> roles;
    private Integer status;
    private LocalDateTime createdAt;
}
