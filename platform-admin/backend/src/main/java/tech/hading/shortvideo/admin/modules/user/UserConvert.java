package tech.hading.shortvideo.admin.modules.user;

import tech.hading.shortvideo.admin.modules.user.entity.User;
import tech.hading.shortvideo.admin.modules.user.entity.UserVO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.Arrays;
import java.util.List;

/** MapStruct 转换器：实体 -> VO，并把逗号分隔角色拆成列表。 */
@Mapper(componentModel = "spring")
public interface UserConvert {

    @Mapping(target = "roles", source = "role")
    UserVO toVO(User user);

    default List<String> toRoles(String role) {
        if (role == null || role.isBlank()) {
            return List.of();
        }
        return Arrays.stream(role.split(",")).map(String::trim).filter(s -> !s.isEmpty()).toList();
    }
}
