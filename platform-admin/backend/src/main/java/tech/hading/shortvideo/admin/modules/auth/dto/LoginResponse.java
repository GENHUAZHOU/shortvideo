package tech.hading.shortvideo.admin.modules.auth.dto;

import tech.hading.shortvideo.admin.security.SecurityUser;
import lombok.Builder;
import lombok.Data;

/** 登录/刷新令牌响应。 */
@Data
@Builder
public class LoginResponse {

    private String accessToken;
    private String refreshToken;
    @Builder.Default
    private String tokenType = "Bearer";
    /** 访问令牌有效期（秒）。 */
    private long expiresIn;
    private SecurityUser userInfo;
}
