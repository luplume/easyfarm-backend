package com.easyfarm.service.impl;

import com.easyfarm.entity.Consumer;
import com.easyfarm.mapper.ConsumerMapper;
import com.easyfarm.service.IConsumerService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * 消费者服务实现类
 */
@Service
public class ConsumerServiceImpl extends ServiceImpl<ConsumerMapper, Consumer> implements IConsumerService {

}
