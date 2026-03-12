package com.easyfarm.service;

import com.easyfarm.entity.Consumer;
import com.baomidou.mybatisplus.extension.service.IService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.easyfarm.common.BusinessException;
import com.easyfarm.entity.dto.*;
import com.easyfarm.entity.vo.ConsumerVo;

public interface IConsumerService extends IService<Consumer> {

    /**
     * 分页查询消费者列表
     * @param consumerQueryReq 查询参数
     * @return 消费者列表
     */
    IPage<ConsumerVo> getConsumersByPage(ConsumerQueryReq consumerQueryReq);

    /**
     * 根据id查询消费者信息
     * @param id 消费者id
     * @return 消费者信息
     */
    ConsumerVo getConsumerById(Integer id);

    /**
     * 创建消费者
     * @param consumerCreateReq 创建参数
     */
    void createConsumer(ConsumerCreateReq consumerCreateReq) throws BusinessException;

    /**
     * 更新消费者信息
     * @param consumerUpdateReq 更新参数
     */
    void updateConsumer(ConsumerUpdateReq consumerUpdateReq) throws BusinessException;

    /**
     * 删除消费者
     * @param id 消费者id
     */
    void deleteConsumer(Integer id) throws BusinessException;

    /**
     * 获取当前用户消费者信息
     * @return 消费者信息
     */
    ConsumerVo getCurrentConsumer();
}
