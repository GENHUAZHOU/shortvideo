package tech.hading.shortvideo.admin.modules.category.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import tech.hading.shortvideo.admin.modules.category.entity.Category;
import org.apache.ibatis.annotations.Mapper;

/** 分类数据访问层。 */
@Mapper
public interface CategoryMapper extends BaseMapper<Category> {
}
