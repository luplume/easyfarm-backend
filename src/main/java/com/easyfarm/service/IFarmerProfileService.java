package com.easyfarm.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.easyfarm.entity.dto.FarmerAuthReq;
import com.easyfarm.entity.dto.OrdersQueryReq;
import com.easyfarm.entity.dto.ProductQueryReq;
import com.easyfarm.entity.vo.FarmerApplyProgressVO;
import com.easyfarm.entity.vo.FarmerProfileVO;
import com.easyfarm.entity.vo.FarmerVo;
import com.easyfarm.entity.vo.OrdersVO;
import com.easyfarm.entity.vo.ProductVO;

public interface IFarmerProfileService {

    FarmerProfileVO getProfile();

    FarmerVo getFarmerInfo();

    void updateFarmerAuth(FarmerAuthReq farmerAuthReq);

    IPage<OrdersVO> getMyOrders(OrdersQueryReq ordersQueryReq);

    IPage<ProductVO> getMyProducts(ProductQueryReq productQueryReq);

    FarmerApplyProgressVO getApplyProgress();
}
