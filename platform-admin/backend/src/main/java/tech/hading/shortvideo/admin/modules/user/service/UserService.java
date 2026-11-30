package tech.hading.shortvideo.admin.modules.user.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import tech.hading.shortvideo.admin.common.BusinessException;
import tech.hading.shortvideo.admin.common.ErrorCode;
import tech.hading.shortvideo.admin.common.PageResult;
import tech.hading.shortvideo.admin.modules.user.entity.User;
import tech.hading.shortvideo.admin.modules.user.entity.UserVO;
import tech.hading.shortvideo.admin.modules.user.UserConvert;
import tech.hading.shortvideo.admin.modules.user.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/** 用户服务：分页查询、状态启停、新增/编辑、密码重置。 */
@Service
@RequiredArgsConstructor
public class UserService extends ServiceImpl<UserMapper, User> {

    private final UserConvert userConvert;
    private final PasswordEncoder passwordEncoder;

    public PageResult<UserVO> pageUsers(long current, long size, String keyword, Integer status) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.like(User::getUsername, keyword).or().like(User::getNickname, keyword);
        }
        if (status != null) {
            wrapper.eq(User::getStatus, status);
        }
        wrapper.orderByDesc(User::getCreatedAt);
        IPage<User> page = page(new Page<>(current, size), wrapper);
        return PageResult.of(page, userConvert::toVO);
    }

    public UserVO getUser(Long id) {
        User user = getById(id);
        if (user == null) {
            throw BusinessException.of(ErrorCode.USER_NOT_FOUND);
        }
        return userConvert.toVO(user);
    }

    /** 新增用户，默认角色为 CREATOR，初始密码为 123456。 */
    public Long createUser(User user) {
        if (getBaseMapper().selectByUsername(user.getUsername()) != null) {
            throw BusinessException.of(ErrorCode.USER_EXISTS);
        }
        user.setId(null);
        user.setPasswordHash(passwordEncoder.encode(
                StringUtils.hasText(user.getPasswordHash()) ? user.getPasswordHash() : "123456"));
        if (!StringUtils.hasText(user.getRole())) {
            user.setRole("CREATOR");
        }
        if (user.getStatus() == null) {
            user.setStatus(1);
        }
        save(user);
        return user.getId();
    }

    public void updateUser(User user) {
        if (user.getId() == null || getById(user.getId()) == null) {
            throw BusinessException.of(ErrorCode.USER_NOT_FOUND);
        }
        // 密码 Hash 字段禁止通过此接口直接覆盖
        user.setPasswordHash(null);
        updateById(user);
    }

    public void updateStatus(Long id, Integer status) {
        User user = getById(id);
        if (user == null) {
            throw BusinessException.of(ErrorCode.USER_NOT_FOUND);
        }
        user.setStatus(status);
        updateById(user);
    }

    public void resetPassword(Long id, String rawPassword) {
        User user = getById(id);
        if (user == null) {
            throw BusinessException.of(ErrorCode.USER_NOT_FOUND);
        }
        user.setPasswordHash(passwordEncoder.encode(rawPassword));
        updateById(user);
    }
}
