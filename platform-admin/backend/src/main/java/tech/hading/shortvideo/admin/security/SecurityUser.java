package tech.hading.shortvideo.admin.security;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 登录用户主体，实现 Spring Security 的 UserDetails。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SecurityUser implements UserDetails {

    private Long userId;
    private String username;
    private String nickname;
    private String avatar;
    @JsonIgnore
    private String password;
    private Integer status;
    private List<String> roles;
    private List<String> permissions;
    private Boolean enabled;
    private Boolean accountNonLocked;

    public static SecurityUser of(Long userId, String username, String password,
                                  Integer status, List<String> roles, List<String> permissions) {
        return SecurityUser.builder()
                .userId(userId)
                .username(username)
                .password(password)
                .status(status)
                .roles(roles == null ? List.of() : roles)
                .permissions(permissions == null ? List.of() : permissions)
                .enabled(status == null || status == 1)
                .accountNonLocked(true)
                .build();
    }

    /** 角色统一加 ROLE_ 前缀，权限保持原值。 */
    @Override
    @JsonIgnore
    public Collection<? extends GrantedAuthority> getAuthorities() {
        List<String> roleAuthorities = roles.stream()
                .map(r -> r.startsWith("ROLE_") ? r : "ROLE_" + r)
                .toList();
        List<String> all = new java.util.ArrayList<>(roleAuthorities);
        all.addAll(permissions);
        return all.stream().map(SimpleGrantedAuthority::new).collect(Collectors.toList());
    }

    @Override
    @JsonIgnore
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    @JsonIgnore
    public boolean isAccountNonLocked() {
        return accountNonLocked == null || accountNonLocked;
    }

    @Override
    @JsonIgnore
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    @JsonIgnore
    public boolean isEnabled() {
        return enabled == null || enabled;
    }
}
