package com.easyfarm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.easyfarm.common.BusinessException;
import com.easyfarm.common.Constants;
import com.easyfarm.entity.Farmer;
import com.easyfarm.entity.Product;
import com.easyfarm.entity.UserRole;
import com.easyfarm.entity.dto.ProductCreateReq;
import com.easyfarm.entity.dto.ProductQueryReq;
import com.easyfarm.entity.dto.ProductUpdateReq;
import com.easyfarm.entity.vo.ProductVO;
import com.easyfarm.mapper.ProductMapper;
import com.easyfarm.service.IFarmerService;
import com.easyfarm.service.IFileStorageService;
import com.easyfarm.service.IProductCategoryService;
import com.easyfarm.service.IProductService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easyfarm.service.IShopService;
import com.easyfarm.service.IUserRoleService;
import com.easyfarm.utils.ProductCodeGenerator;
import com.easyfarm.utils.UrlUtils;
import com.easyfarm.security.UserContext;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ProductServiceImpl extends ServiceImpl<ProductMapper, Product> implements IProductService {

    @Autowired
    private IProductCategoryService categoryService;

    @Autowired
    private IUserRoleService userRoleService;

    @Autowired
    private IFarmerService farmerService;

    @Autowired
    private IShopService shopService;

    @Autowired
    private IFileStorageService fileStorageService;

    @Override
    public IPage<ProductVO> getProductPage(ProductQueryReq queryReq) {
        Page<ProductVO> page = new Page<>(queryReq.getCurrent(), queryReq.getSize());
        
        if (queryReq.getCategoryId() != null) {
            List<Integer> categoryIds = categoryService.getCategoryIdsWithChildren(queryReq.getCategoryId());
            queryReq.setCategoryIds(categoryIds);
        }

        String currentRole = queryReq.getCurrentRole();
        Integer userId = UserContext.isAuthenticated() ? UserContext.getUserId() : null;
        
        if (Constants.ROLE_ADMIN_CODE.equals(currentRole)) {
            if (userId == null) {
                throw new BusinessException(401, "请先登录");
            }
            List<Integer> roleIds = getUserRoleIds(userId);
            if (!roleIds.contains(Constants.ROLE_SUPER_ID) && !roleIds.contains(Constants.ROLE_ADMIN_ID)) {
                throw new BusinessException(403, "无权限访问");
            }
        } else if (Constants.ROLE_FARMER_CODE.equals(currentRole)) {
            if (userId == null) {
                throw new BusinessException(401, "请先登录");
            }
            List<Integer> roleIds = getUserRoleIds(userId);
            if (!roleIds.contains(Constants.ROLE_FARMER_ID)) {
                throw new BusinessException(403, "无权限访问，需要农户角色");
            }
            Integer farmerId = getFarmerIdByUserId(userId);
            if (farmerId == null) {
                throw new BusinessException(201, "您不是农户");
            }
            queryReq.setFarmerId(farmerId);
        } else {
            if (queryReq.getStatus() == null) {
                queryReq.setStatus(Constants.PRODUCT_STATUS_ONLINE);
            }
        }
        
        IPage<ProductVO> result = baseMapper.selectProductPage(page, queryReq);
        
        List<Integer> categoryIds = result.getRecords().stream()
                .map(ProductVO::getCategoryId)
                .distinct()
                .collect(Collectors.toList());
        Map<Integer, String> categoryPathMap = categoryService.batchBuildCategoryPath(categoryIds);
        for (ProductVO vo : result.getRecords()) {
            vo.setCategoryPath(categoryPathMap.get(vo.getCategoryId()));
            vo.setCoverImage(UrlUtils.getFullUrl(vo.getCoverImage()));
            vo.setSliderImages(processSliderImages(vo.getSliderImages()));
            vo.setShopAvatar(UrlUtils.getFullUrl(vo.getShopAvatar()));
        }
        
        return result;
    }

    @Override
    public ProductVO getProductById(Integer id) {
        Product product = getById(id);
        if (product == null) {
            throw new BusinessException(201, "商品不存在");
        }
        return convertToVo(product);
    }

    @Override
    public void createProduct(ProductCreateReq productCreateReq) {
        Integer userId = UserContext.getUserId();

        Integer farmerId = getFarmerIdByUserId(userId);
        if (farmerId == null) {
            throw new BusinessException(201, "您不是农户，无法创建商品");
        }

        Product product = new Product();
        BeanUtils.copyProperties(productCreateReq, product);
        
        product.setCoverImage(UrlUtils.getRelativeUrl(productCreateReq.getCoverImage()));
        product.setSliderImages(processSliderImagesToRelative(productCreateReq.getSliderImages()));
        
        String productCode = generateProductCode();
        product.setProductCode(productCode);
        product.setFarmerId(farmerId);
        
        Integer shopId = getShopIdByFarmerId(farmerId);
        if (shopId != null) {
            product.setShopId(shopId);
        }
        
        product.setStatus(Constants.PRODUCT_STATUS_OFFLINE);
        product.setCreatedTime(LocalDateTime.now());
        product.setUpdatedTime(LocalDateTime.now());
        product.setIsDeleted(0);
        
        save(product);
    }

    @Override
    public void updateProduct(ProductUpdateReq productUpdateReq) throws BusinessException {
        Product existingProduct = getById(productUpdateReq.getId());
        if (existingProduct == null) {
            throw new BusinessException(201, "商品不存在");
        }

        checkProductPermission(existingProduct.getFarmerId());

        String newCoverImage = UrlUtils.getRelativeUrl(productUpdateReq.getCoverImage());
        if (StringUtils.hasText(newCoverImage) 
                && !newCoverImage.equals(existingProduct.getCoverImage())) {
            if (StringUtils.hasText(existingProduct.getCoverImage())) {
                fileStorageService.deleteFile(existingProduct.getCoverImage());
            }
        }
        
        String newSliderImages = processSliderImagesToRelative(productUpdateReq.getSliderImages());
        if (StringUtils.hasText(newSliderImages) 
                && !newSliderImages.equals(existingProduct.getSliderImages())) {
            deleteRemovedSliderImages(existingProduct.getSliderImages(), newSliderImages);
        }
        
        productUpdateReq.setCoverImage(newCoverImage);
        productUpdateReq.setSliderImages(newSliderImages);
        
        BeanUtils.copyProperties(productUpdateReq, existingProduct, "id", "productCode", "farmerId", "shopId", "createdTime", "isDeleted");
        existingProduct.setUpdatedTime(LocalDateTime.now());
        
        updateById(existingProduct);
    }

    @Override
    public void deleteProduct(Integer id) throws BusinessException {
        Product product = getById(id);
        if (product == null) {
            throw new BusinessException(201, "商品不存在");
        }

        checkProductPermission(product.getFarmerId());

        if (StringUtils.hasText(product.getCoverImage())) {
            fileStorageService.deleteFile(product.getCoverImage());
        }
        
        if (StringUtils.hasText(product.getSliderImages())) {
            deleteRemovedSliderImages(product.getSliderImages(), null);
        }

        removeById(id);
    }

    private void checkProductPermission(Integer productFarmerId) {
        Integer userId = UserContext.getUserId();

        List<Integer> roleIds = getUserRoleIds(userId);
        
        if (roleIds.contains(Constants.ROLE_SUPER_ID) || roleIds.contains(Constants.ROLE_ADMIN_ID)) {
            return;
        }
        
        if (roleIds.contains(Constants.ROLE_FARMER_ID)) {
            Integer farmerId = getFarmerIdByUserId(userId);
            if (farmerId == null || !farmerId.equals(productFarmerId)) {
                throw new BusinessException(201, "您无权操作此商品");
            }
            return;
        }
        
        throw new BusinessException(201, "您无权操作此商品");
    }

    /**
     * 根据用户ID获取角色ID列表
     * @param userId 用户ID
     * @return 角色ID列表
     */
    private List<Integer> getUserRoleIds(Integer userId) {
        LambdaQueryWrapper<UserRole> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserRole::getUserId, userId)
               .select(UserRole::getRoleId);
        return userRoleService.list(wrapper)
                .stream()
                .map(UserRole::getRoleId)
                .collect(Collectors.toList());
    }

    /**
     * 根据用户ID获取农户ID
     * @param userId 用户ID
     * @return 农户ID，不存在则返回null
     */
    private Integer getFarmerIdByUserId(Integer userId) {
        LambdaQueryWrapper<Farmer> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Farmer::getUserId, userId)
               .select(Farmer::getId);
        Farmer farmer = farmerService.getOne(wrapper);
        return farmer != null ? farmer.getId() : null;
    }

    /**
     * 根据农户ID获取店铺ID
     * @param farmerId 农户ID
     * @return 店铺ID，不存在则返回null
     */
    private Integer getShopIdByFarmerId(Integer farmerId) {
        LambdaQueryWrapper<com.easyfarm.entity.Shop> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(com.easyfarm.entity.Shop::getFarmerId, farmerId)
               .select(com.easyfarm.entity.Shop::getId);
        com.easyfarm.entity.Shop shop = shopService.getOne(wrapper);
        return shop != null ? shop.getId() : null;
    }

    /**
     * 生成产品编号
     * 格式：前缀 + 年月日 + 4位序号
     * @return 产品编号
     */
    private String generateProductCode() {
        String prefix = Constants.PRODUCT_CODE_PREFIX + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String maxCode = baseMapper.selectMaxProductCodeByPrefix(prefix);
        return ProductCodeGenerator.generate(maxCode);
    }

    /**
     * 删除被移除的轮播图图片
     * @param oldImages 旧的图片列表字符串
     * @param newImages 新的图片列表字符串
     */
    private void deleteRemovedSliderImages(String oldImages, String newImages) {
        List<String> oldImageList = parseImageList(oldImages);
        List<String> newImageList = parseImageList(newImages);
        
        for (String oldImage : oldImageList) {
            if (!newImageList.contains(oldImage)) {
                fileStorageService.deleteFile(oldImage);
            }
        }
    }

    /**
     * 解析图片列表字符串
     * @param images 图片列表字符串，格式如 "[url1, url2]" 或 "url1, url2"
     * @return 图片URL列表
     */
    private List<String> parseImageList(String images) {
        if (!StringUtils.hasText(images)) {
            return new ArrayList<>();
        }
        
        try {
            String cleaned = images.trim();
            if (cleaned.startsWith("[") && cleaned.endsWith("]")) {
                cleaned = cleaned.substring(1, cleaned.length() - 1);
            }
            
            List<String> result = new ArrayList<>();
            if (cleaned.isEmpty()) {
                return result;
            }
            
            String[] parts = cleaned.split(",");
            for (String part : parts) {
                String url = part.trim().replace("\"", "");
                if (StringUtils.hasText(url)) {
                    result.add(url);
                }
            }
            return result;
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    private ProductVO convertToVo(Product product) {
        ProductVO vo = new ProductVO();
        BeanUtils.copyProperties(product, vo);
        
        vo.setCoverImage(UrlUtils.getFullUrl(product.getCoverImage()));
        vo.setSliderImages(processSliderImages(product.getSliderImages()));
        
        if (product.getCategoryId() != null) {
            String categoryPath = categoryService.buildCategoryPath(product.getCategoryId());
            vo.setCategoryPath(categoryPath);
        }
        
        if (product.getShopId() != null) {
            com.easyfarm.entity.Shop shop = shopService.getById(product.getShopId());
            if (shop != null) {
                vo.setShopName(shop.getShopName());
                vo.setShopAvatar(UrlUtils.getFullUrl(shop.getAvatar()));
                vo.setShopDescription(shop.getDescription());
            }
        }
        
        return vo;
    }

    private String processSliderImages(String sliderImages) {
        if (!StringUtils.hasText(sliderImages)) {
            return sliderImages;
        }
        
        try {
            String cleaned = sliderImages.trim();
            if (cleaned.startsWith("[") && cleaned.endsWith("]")) {
                cleaned = cleaned.substring(1, cleaned.length() - 1);
            }
            
            if (cleaned.isEmpty()) {
                return sliderImages;
            }
            
            StringBuilder result = new StringBuilder("[");
            String[] parts = cleaned.split(",");
            for (int i = 0; i < parts.length; i++) {
                String url = parts[i].trim().replace("\"", "");
                if (StringUtils.hasText(url)) {
                    if (i > 0) {
                        result.append(",");
                    }
                    result.append("\"").append(UrlUtils.getFullUrl(url)).append("\"");
                }
            }
            result.append("]");
            return result.toString();
        } catch (Exception e) {
            return sliderImages;
        }
    }
    
    private String processSliderImagesToRelative(String sliderImages) {
        if (!StringUtils.hasText(sliderImages)) {
            return sliderImages;
        }
        
        try {
            String cleaned = sliderImages.trim();
            if (cleaned.startsWith("[") && cleaned.endsWith("]")) {
                cleaned = cleaned.substring(1, cleaned.length() - 1);
            }
            
            if (cleaned.isEmpty()) {
                return sliderImages;
            }
            
            StringBuilder result = new StringBuilder("[");
            String[] parts = cleaned.split(",");
            for (int i = 0; i < parts.length; i++) {
                String url = parts[i].trim().replace("\"", "");
                if (StringUtils.hasText(url)) {
                    if (i > 0) {
                        result.append(",");
                    }
                    result.append("\"").append(UrlUtils.getRelativeUrl(url)).append("\"");
                }
            }
            result.append("]");
            return result.toString();
        } catch (Exception e) {
            return sliderImages;
        }
    }
}
