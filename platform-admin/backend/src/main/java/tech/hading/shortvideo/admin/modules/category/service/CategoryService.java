package tech.hading.shortvideo.admin.modules.category.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import tech.hading.shortvideo.admin.common.BusinessException;
import tech.hading.shortvideo.admin.common.ErrorCode;
import tech.hading.shortvideo.admin.modules.category.entity.Category;
import tech.hading.shortvideo.admin.modules.category.mapper.CategoryMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** 分类服务：平铺列表、树形结构、增删改与停用。 */
@Service
@RequiredArgsConstructor
public class CategoryService extends ServiceImpl<CategoryMapper, Category> {

    public List<Category> listAll() {
        return list(new LambdaQueryWrapper<Category>().orderByAsc(Category::getSort));
    }

    /** 首页动态 Tab 使用的启用一级分类，按 sort 升序。 */
    public List<Category> listFirstLevel() {
        return list(new LambdaQueryWrapper<Category>()
                .and(w -> w.isNull(Category::getParentId).or().eq(Category::getParentId, 0L))
                .eq(Category::getStatus, 1)
                .orderByAsc(Category::getSort, Category::getId));
    }

    /** 组装二级分类树。 */
    public List<Category> tree() {
        List<Category> all = listAll();
        Map<Long, List<Category>> childrenMap = all.stream()
                .filter(c -> c.getParentId() != null && c.getParentId() > 0)
                .collect(Collectors.groupingBy(Category::getParentId));
        List<Category> roots = all.stream()
                .filter(c -> c.getParentId() == null || c.getParentId() == 0)
                .sorted(Comparator.comparing(c -> c.getSort() == null ? 999 : c.getSort()))
                .collect(Collectors.toCollection(ArrayList::new));
        roots.forEach(root -> {
            List<Category> children = childrenMap.getOrDefault(root.getId(), List.of());
            if (children != null && !children.isEmpty()) {
                children.sort(Comparator.comparing(c -> c.getSort() == null ? 999 : c.getSort()));
            }
            root.setChildren(children);
        });
        return roots;
    }

    public Long create(Category category) {
        category.setId(null);
        if (category.getStatus() == null) {
            category.setStatus(1);
        }
        save(category);
        return category.getId();
    }

    public void update(Category category) {
        if (category.getId() == null || getById(category.getId()) == null) {
            throw BusinessException.of(ErrorCode.PARAM_ERROR, "分类不存在");
        }
        if (category.getId().equals(category.getParentId())) {
            throw BusinessException.of(ErrorCode.PARAM_ERROR, "父分类不能是自己");
        }
        updateById(category);
    }

    /** 存在子分类时禁止删除。 */
    public void remove(Long id) {
        long childCount = count(new LambdaQueryWrapper<Category>().eq(Category::getParentId, id));
        if (childCount > 0) {
            throw BusinessException.of(ErrorCode.PARAM_ERROR, "请先删除子分类");
        }
        removeById(id);
    }
}
