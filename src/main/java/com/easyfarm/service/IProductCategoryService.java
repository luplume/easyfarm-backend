package com.easyfarm.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.easyfarm.entity.ProductCategory;
import com.baomidou.mybatisplus.extension.service.IService;
import com.easyfarm.entity.dto.ProductCategoryQueryReq;
import com.easyfarm.entity.vo.ProductCategoryTreeVO;
import com.easyfarm.entity.vo.ProductCategoryVO;

import java.util.List;
import java.util.Map;

/**
 * 商品分类服务接口
 */
public interface IProductCategoryService extends IService<ProductCategory> {

    /**
     * 分页查询商品分类列表
     * @param queryReq 查询请求参数
     * @return 商品分类列表
     */
    IPage<ProductCategoryVO> getCategoryPage(ProductCategoryQueryReq queryReq);

    /**
     * 获取商品分类树形结构
     * @return 商品分类树形结构
     */
    List<ProductCategoryTreeVO> getCategoryTree();

    /**
     * 获取指定分类及其所有子分类的ID列表
     * @param categoryId 分类ID
     * @return 分类ID列表（包含自身）
     */
    List<Integer> getCategoryIdsWithChildren(Integer categoryId);

    /**
     * 批量获取指定分类及其所有子分类的ID列表
     * 一次查询全部分类，在内存中递归构建，避免多层递归查询数据库
     * @param categoryIds 分类ID列表
     * @return 分类ID及其子分类ID列表的映射
     */
    Map<Integer, List<Integer>> batchGetCategoryIdsWithChildren(List<Integer> categoryIds);

    /**
     * 新增商品分类
     * @param productCategory 商品分类
     * @return 是否成功
     */
    boolean addCategory(ProductCategory productCategory);

    /**
     * 更新商品分类
     * @param productCategory 商品分类
     * @return 是否成功
     */
    boolean updateCategory(ProductCategory productCategory);

    /**
     * 删除商品分类
     * @param id 分类ID
     * @return 是否成功
     */
    boolean deleteCategory(Integer id);

    /**
     * 构建分类完整路径
     * @param categoryId 分类ID
     * @return 分类完整路径（如：水果 / 热带水果 / 芒果）
     */
    String buildCategoryPath(Integer categoryId);

    /**
     * 批量构建分类完整路径
     * 一次查询全部分类，在内存中批量构建路径，避免N+1查询
     * @param categoryIds 分类ID列表
     * @return 分类ID与路径的映射
     */
    Map<Integer, String> batchBuildCategoryPath(List<Integer> categoryIds);
}
