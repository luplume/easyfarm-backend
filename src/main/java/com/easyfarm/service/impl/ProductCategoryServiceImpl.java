package com.easyfarm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.easyfarm.common.BusinessException;
import com.easyfarm.entity.ProductCategory;
import com.easyfarm.entity.dto.ProductCategoryCreateReq;
import com.easyfarm.entity.dto.ProductCategoryQueryReq;
import com.easyfarm.entity.dto.ProductCategoryUpdateReq;
import com.easyfarm.entity.vo.ProductCategoryTreeVO;
import com.easyfarm.entity.vo.ProductCategoryVO;
import com.easyfarm.mapper.ProductCategoryMapper;
import com.easyfarm.service.IProductCategoryService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class ProductCategoryServiceImpl extends ServiceImpl<ProductCategoryMapper, ProductCategory> implements IProductCategoryService {

    @Override
    public IPage<ProductCategoryVO> getCategoryPage(ProductCategoryQueryReq queryReq) {
        Page<ProductCategoryVO> page = new Page<>(queryReq.getCurrent(), queryReq.getSize());
        return baseMapper.selectCategoryPage(page, queryReq);
    }

    @Override
    public List<ProductCategoryTreeVO> getCategoryTree() {
        List<ProductCategory> allCategories = this.list();
        
        List<ProductCategoryTreeVO> voList = allCategories.stream().map(category -> {
            ProductCategoryTreeVO vo = new ProductCategoryTreeVO();
            BeanUtils.copyProperties(category, vo);
            vo.setChildren(new ArrayList<>());
            return vo;
        }).collect(Collectors.toList());
        
        Map<Integer, ProductCategoryTreeVO> voMap = voList.stream()
                .collect(Collectors.toMap(ProductCategoryTreeVO::getId, vo -> vo));
        
        List<ProductCategoryTreeVO> tree = new ArrayList<>();
        for (ProductCategoryTreeVO vo : voList) {
            if (vo.getParentId() == null || vo.getParentId() == 0) {
                tree.add(vo);
            } else {
                ProductCategoryTreeVO parent = voMap.get(vo.getParentId());
                if (parent != null) {
                    parent.getChildren().add(vo);
                }
            }
        }
        
        return tree;
    }

    @Override
    public void createCategory(ProductCategoryCreateReq createReq) {
        ProductCategory productCategory = new ProductCategory();
        BeanUtils.copyProperties(createReq, productCategory);
        if (productCategory.getParentId() == null) {
            productCategory.setParentId(0);
        }
        if (productCategory.getSort() == null) {
            productCategory.setSort(0);
        }
        this.save(productCategory);
    }

    @Override
    public void updateCategory(ProductCategoryUpdateReq updateReq) {
        ProductCategory existingCategory = this.getById(updateReq.getId());
        if (existingCategory == null) {
            throw new BusinessException(201, "商品分类不存在");
        }
        
        if (updateReq.getParentId() != null && updateReq.getParentId() != 0) {
            if (updateReq.getId().equals(updateReq.getParentId())) {
                throw new BusinessException(201, "父分类不能选择自己");
            }
            if (isChildOf(updateReq.getParentId(), updateReq.getId())) {
                throw new BusinessException(201, "父分类不能选择自己的子分类");
            }
        }
        
        ProductCategory productCategory = new ProductCategory();
        BeanUtils.copyProperties(updateReq, productCategory);
        this.updateById(productCategory);
    }

    /**
     * 判断分类是否是某个分类的子分类
     * @param parentId 父分类ID
     * @param targetId 目标分类ID
     * @return 是否是子分类
     */
    private boolean isChildOf(Integer parentId, Integer targetId) {
        Set<Integer> visited = new HashSet<>();
        Integer currentId = parentId;

        while (currentId != null && currentId != 0) {
            if (visited.contains(currentId)) {
                break;
            }
            visited.add(currentId);

            if (currentId.equals(targetId)) {
                return true;
            }

            ProductCategory category = this.getById(currentId);
            if (category == null) {
                break;
            }
            currentId = category.getParentId();
        }

        return false;
    }

    @Override
    public void deleteCategory(Integer id) {
        long childCount = this.count(new LambdaQueryWrapper<ProductCategory>()
                .eq(ProductCategory::getParentId, id));
        if (childCount > 0) {
            throw new BusinessException(201, "该分类下存在子分类，无法删除");
        }
        this.removeById(id);
    }

    /**
     * 获取分类ID及其子分类的ID列表
     * @param categoryId 分类ID
     * @return 分类ID及其子分类的ID列表
     */
    @Override
    public List<Integer> getCategoryIdsWithChildren(Integer categoryId) {
        List<Integer> result = new ArrayList<>();
        if (categoryId == null) {
            return result;
        }
        
        // 一次查询全部分类，构建父子关系映射
        List<ProductCategory> allCategories = this.list();
        Map<Integer, List<Integer>> parentChildrenMap = new HashMap<>();
        for (ProductCategory category : allCategories) {
            Integer parentId = category.getParentId();
            if (parentId != null && parentId != 0) {
                parentChildrenMap.computeIfAbsent(parentId, k -> new ArrayList<>()).add(category.getId());
            }
        }
        
        result.add(categoryId);
        collectChildCategoryIdsFromMap(categoryId, parentChildrenMap, result);
        return result;
    }

    /**
     * 批量获取指定分类及其所有子分类的ID列表
     * 一次查询全部分类，在内存中递归构建，避免多层递归查询数据库
     * @param categoryIds 分类ID列表
     * @return 分类ID及其子分类ID列表的映射
     */
    @Override
    public Map<Integer, List<Integer>> batchGetCategoryIdsWithChildren(List<Integer> categoryIds) {
        Map<Integer, List<Integer>> result = new HashMap<>();
        if (categoryIds == null || categoryIds.isEmpty()) {
            return result;
        }
        
        // 一次查询全部分类，构建父子关系映射
        List<ProductCategory> allCategories = this.list();
        Map<Integer, List<Integer>> parentChildrenMap = new HashMap<>();
        for (ProductCategory category : allCategories) {
            Integer parentId = category.getParentId();
            if (parentId != null && parentId != 0) {
                parentChildrenMap.computeIfAbsent(parentId, k -> new ArrayList<>()).add(category.getId());
            }
        }
        
        // 为每个分类ID递归收集子分类
        for (Integer categoryId : categoryIds) {
            if (categoryId != null) {
                List<Integer> ids = new ArrayList<>();
                ids.add(categoryId);
                collectChildCategoryIdsFromMap(categoryId, parentChildrenMap, ids);
                result.put(categoryId, ids);
            }
        }
        
        return result;
    }

    /**
     * 从内存映射中递归获取子分类ID列表
     * @param parentId 父分类ID
     * @param parentChildrenMap 父子关系映射
     * @param result 结果列表
     */
    private void collectChildCategoryIdsFromMap(Integer parentId, Map<Integer, List<Integer>> parentChildrenMap, List<Integer> result) {
        List<Integer> children = parentChildrenMap.get(parentId);
        if (children != null) {
            for (Integer childId : children) {
                result.add(childId);
                collectChildCategoryIdsFromMap(childId, parentChildrenMap, result);
            }
        }
    }

    /**
     * 构建分类路径
     * @param categoryId 分类ID
     * @return 分类路径
     */
    @Override
    public String buildCategoryPath(Integer categoryId) {
        if (categoryId == null || categoryId == 0) {
            return "";
        }
        Map<Integer, ProductCategory> categoryMap = this.list().stream()
                .collect(Collectors.toMap(ProductCategory::getId, c -> c));
        return buildCategoryPathInternal(categoryId, categoryMap);
    }

    /**
     * 递归构建分类路径
     * @param categoryId 分类ID
     * @param categoryMap 分类映射
     * @return 分类路径
     */
    private String buildCategoryPathInternal(Integer categoryId, Map<Integer, ProductCategory> categoryMap) {
        List<String> pathNames = new ArrayList<>();
        Integer currentId = categoryId;

        while (currentId != null && currentId != 0) {
            ProductCategory category = categoryMap.get(currentId);
            if (category == null) {
                break;
            }
            pathNames.add(0, category.getCategoryName());
            currentId = category.getParentId();
        }

        return String.join(" / ", pathNames);
    }

    /**
     * 批量构建分类完整路径
     * 一次查询全部分类，在内存中批量构建路径，避免N+1查询
     * @param categoryIds 分类ID列表
     * @return 分类ID与路径的映射
     */
    @Override
    public Map<Integer, String> batchBuildCategoryPath(List<Integer> categoryIds) {
        Map<Integer, String> result = new HashMap<>();
        if (categoryIds == null || categoryIds.isEmpty()) {
            return result;
        }
        
        Map<Integer, ProductCategory> categoryMap = this.list().stream()
                .collect(Collectors.toMap(ProductCategory::getId, c -> c));
        
        for (Integer categoryId : categoryIds) {
            if (categoryId != null && categoryId != 0) {
                result.put(categoryId, buildCategoryPathInternal(categoryId, categoryMap));
            }
        }
        
        return result;
    }
}
