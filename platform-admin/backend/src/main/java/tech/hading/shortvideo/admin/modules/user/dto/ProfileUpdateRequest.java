package tech.hading.shortvideo.admin.modules.user.dto;

import jakarta.validation.constraints.Size;
import lombok.Data;

/** 用户中心资料更新请求。 */
@Data
public class ProfileUpdateRequest {

    @Size(max = 64, message = "昵称不能超过 64 位")
    private String nickname;

    @Size(max = 512, message = "头像地址不能超过 512 位")
    private String avatar;

    @Size(max = 20, message = "手机号不能超过 20 位")
    private String phone;

    @Size(max = 128, message = "邮箱不能超过 128 位")
    private String email;
}
