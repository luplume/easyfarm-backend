package com.easyfarm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.easyfarm.common.BusinessException;
import com.easyfarm.entity.Consumer;
import com.easyfarm.entity.User;
import com.easyfarm.entity.dto.*;
import com.easyfarm.entity.vo.ConsumerVo;
import com.easyfarm.mapper.ConsumerMapper;
import com.easyfarm.mapper.UserMapper;
import com.easyfarm.service.IConsumerService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easyfarm.security.UserContext;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class ConsumerServiceImpl extends ServiceImpl<ConsumerMapper, Consumer> implements IConsumerService {

    @Autowired
    UserMapper userMapper;

    @Override
    public IPage<ConsumerVo> getConsumersByPage(ConsumerQueryReq consumerQueryReq) {
        Page<ConsumerVo> page = new Page<>(consumerQueryReq.getCurrent(), consumerQueryReq.getSize());
        return baseMapper.selectConsumerPage(page, consumerQueryReq);
    }

    @Override
    public ConsumerVo getConsumerById(Integer id) {
        Consumer consumer = getById(id);
        if (consumer == null) {
            throw new BusinessException(201, "消费者不存在");
        }
        return convertToVo(consumer);
    }

    @Override
    public void createConsumer(ConsumerCreateReq consumerCreateReq) throws BusinessException {
        Consumer existingConsumer = baseMapper.selectOne(
                new LambdaQueryWrapper<Consumer>()
                        .eq(Consumer::getUserId, consumerCreateReq.getUserId())
        );
        if (existingConsumer != null) {
            throw new BusinessException(201, "该用户已存在消费者信息");
        }

        Consumer consumer = new Consumer();
        BeanUtils.copyProperties(consumerCreateReq, consumer);
        consumer.setCreatedTime(LocalDateTime.now());
        consumer.setUpdatedTime(LocalDateTime.now());
        save(consumer);
    }

    @Override
    public void updateConsumer(ConsumerUpdateReq consumerUpdateReq) throws BusinessException {
        Consumer existingConsumer = getById(consumerUpdateReq.getId());
        if (existingConsumer == null) {
            throw new BusinessException(201, "消费者不存在");
        }

        BeanUtils.copyProperties(consumerUpdateReq, existingConsumer, "id", "userId", "createdTime");
        existingConsumer.setUpdatedTime(LocalDateTime.now());
        updateById(existingConsumer);
    }

    @Override
    public void deleteConsumer(Integer id) throws BusinessException {
        Consumer consumer = getById(id);
        if (consumer == null) {
            throw new BusinessException(201, "消费者不存在");
        }

        removeById(id);
    }

    @Override
    public ConsumerVo getCurrentConsumer() {
        Integer userId = UserContext.getUserId();
        if (userId == null) {
            return null;
        }

        Consumer consumer = baseMapper.selectOne(
                new LambdaQueryWrapper<Consumer>()
                        .eq(Consumer::getUserId, userId)
        );

        if (consumer == null) {
            return null;
        }

        return convertToVo(consumer);
    }

    private ConsumerVo convertToVo(Consumer consumer) {
        ConsumerVo vo = new ConsumerVo();
        BeanUtils.copyProperties(consumer, vo);
        
        if (consumer.getUserId() != null) {
            User user = userMapper.selectById(consumer.getUserId());
            if (user != null) {
                vo.setUsername(user.getUsername());
                vo.setPhone(user.getPhone());
            }
        }
        
        return vo;
    }
}
