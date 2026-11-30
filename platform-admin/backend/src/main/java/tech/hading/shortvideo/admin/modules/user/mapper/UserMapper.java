package tech.hading.shortvideo.admin.modules.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import tech.hading.shortvideo.admin.modules.user.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/** 用户数据访问层。 */
@Mapper
public interface UserMapper extends BaseMapper<User> {

    @Select("SELECT * FROM users WHERE username = #{username} LIMIT 1")
    User selectByUsername(@Param("username") String username);

    @Select("SELECT COUNT(*) FROM users WHERE role LIKE '%' || #{role} || '%'")
    long countByRole(@Param("role") String role);
}
