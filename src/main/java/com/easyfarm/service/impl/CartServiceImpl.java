package com.easyfarm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.easyfarm.common.BusinessException;
import com.easyfarm.entity.Consumer;
import com.easyfarm.entity.Product;
import com.easyfarm.entity.Shop;
import com.easyfarm.entity.ShoppingCart;
import com.easyfarm.entity.dto.*;
import com.easyfarm.entity.vo.CartVo;
import com.easyfarm.mapper.ConsumerMapper;
import com.easyfarm.mapper.ProductMapper;
import com.easyfarm.mapper.ShopMapper;
import com.easyfarm.mapper.CartMapper;
import com.easyfarm.service.ICartService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easyfarm.utils.UrlUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class CartServiceImpl extends ServiceImpl<CartMapper, ShoppingCart> implements ICartService {

    @Autowired
    private ProductMapper productMapper;

    @Autowired
    private ConsumerMapper consumerMapper;

    @Autowired
    private ShopMapper shopMapper;

    @Override
    public IPage<CartVo> getCartsByPage(CartQueryReq cartQueryReq) {
        Page<CartVo> page = new Page<>(cartQueryReq.getCurrent(), cartQueryReq.getSize());
        IPage<CartVo> result = baseMapper.selectCartPage(page, cartQueryReq);
        
        for (CartVo vo : result.getRecords()) {
            vo.setProductCoverImage(UrlUtils.getFullUrl(vo.getProductCoverImage()));
            vo.setShopAvatar(UrlUtils.getFullUrl(vo.getShopAvatar()));
        }
        
        return result;
    }

    @Override
    public CartVo getCartById(Integer id) {
        ShoppingCart cart = getById(id);
        if (cart == null) {
            throw new BusinessException(201, "购物车记录不存在");
        }
        return convertToVo(cart);
    }

    @Override
    public void createCart(CartCreateReq cartCreateReq) throws BusinessException {
        Product product = productMapper.selectById(cartCreateReq.getProductId());
        if (product == null) {
            throw new BusinessException(201, "商品不存在");
        }

        if (product.getStock() < cartCreateReq.getQuantity()) {
            throw new BusinessException(201, "商品库存不足");
        }

        ShoppingCart existingCart = baseMapper.selectOne(
                new LambdaQueryWrapper<ShoppingCart>()
                        .eq(ShoppingCart::getConsumerId, cartCreateReq.getConsumerId())
                        .eq(ShoppingCart::getProductId, cartCreateReq.getProductId())
        );

        if (existingCart != null) {
            int newQuantity = existingCart.getQuantity() + cartCreateReq.getQuantity();
            if (product.getStock() < newQuantity) {
                throw new BusinessException(201, "商品库存不足");
            }
            existingCart.setQuantity(newQuantity);
            existingCart.setUpdatedTime(LocalDateTime.now());
            updateById(existingCart);
        } else {
            ShoppingCart cart = new ShoppingCart();
            cart.setConsumerId(cartCreateReq.getConsumerId());
            cart.setProductId(cartCreateReq.getProductId());
            cart.setQuantity(cartCreateReq.getQuantity());
            cart.setCreatedTime(LocalDateTime.now());
            cart.setUpdatedTime(LocalDateTime.now());
            save(cart);
        }
    }

    @Override
    public void updateCart(CartUpdateReq cartUpdateReq) throws BusinessException {
        ShoppingCart existingCart = getById(cartUpdateReq.getId());
        if (existingCart == null) {
            throw new BusinessException(201, "购物车记录不存在");
        }

        Product product = productMapper.selectById(existingCart.getProductId());
        if (product == null) {
            throw new BusinessException(201, "商品不存在");
        }

        if (cartUpdateReq.getQuantity() != null && product.getStock() < cartUpdateReq.getQuantity()) {
            throw new BusinessException(201, "商品库存不足");
        }

        existingCart.setQuantity(cartUpdateReq.getQuantity());
        existingCart.setUpdatedTime(LocalDateTime.now());
        updateById(existingCart);
    }

    @Override
    public void deleteCart(Integer id) throws BusinessException {
        ShoppingCart cart = getById(id);
        if (cart == null) {
            throw new BusinessException(201, "购物车记录不存在");
        }
        removeById(id);
    }

    @Override
    public void deleteBatch(List<Integer> ids) throws BusinessException {
        if (ids == null || ids.isEmpty()) {
            throw new BusinessException(201, "删除ID列表不能为空");
        }
        removeByIds(ids);
    }

    private CartVo convertToVo(ShoppingCart cart) {
        CartVo vo = new CartVo();
        vo.setId(cart.getId());
        vo.setConsumerId(cart.getConsumerId());
        vo.setProductId(cart.getProductId());
        vo.setQuantity(cart.getQuantity());
        vo.setCreatedTime(cart.getCreatedTime());
        vo.setUpdatedTime(cart.getUpdatedTime());

        if (cart.getConsumerId() != null) {
            Consumer consumer = consumerMapper.selectById(cart.getConsumerId());
            if (consumer != null) {
                vo.setConsumerNickname(consumer.getNickname());
            }
        }

        if (cart.getProductId() != null) {
            Product product = productMapper.selectById(cart.getProductId());
            if (product != null) {
                vo.setProductName(product.getProductName());
                vo.setProductCoverImage(UrlUtils.getFullUrl(product.getCoverImage()));
                vo.setProductPrice(product.getPrice());
                vo.setProductStock(product.getStock());
                vo.setProductSpec(product.getDescription());
                if (product.getPrice() != null && cart.getQuantity() != null) {
                    vo.setSubtotal(product.getPrice().multiply(new BigDecimal(cart.getQuantity())));
                }
                // 判断是否失效
                boolean invalid = product.getStock() < cart.getQuantity() || product.getStatus() == 0 || product.getIsDeleted() == 1;
                vo.setIsInvalid(invalid);
                // 填充店铺信息
                if (product.getShopId() != null) {
                    Shop shop = shopMapper.selectById(product.getShopId());
                    if (shop != null) {
                        vo.setShopId(shop.getId());
                        vo.setShopName(shop.getShopName());
                        vo.setShopAvatar(UrlUtils.getFullUrl(shop.getAvatar()));
                    }
                }
            }
        }

        return vo;
    }
}
