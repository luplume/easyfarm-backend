package com.easyfarm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.easyfarm.entity.*;
import com.easyfarm.entity.dto.UserDto;
import com.easyfarm.entity.dto.UserQueryReq;
import com.easyfarm.entity.vo.CurrentUserVo;
import com.easyfarm.entity.vo.UserVo;
import com.easyfarm.mapper.UserMapper;
import com.easyfarm.service.*;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

import com.easyfarm.common.Constants;

/**
 * 用户服务实现类
 */
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements IUserService {

    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private IConsumerService consumerService;
    
    @Autowired
    private IFarmerService farmerService;

    @Autowired
    private IAdminService adminService;
    
    @Autowired
    private IUserRoleService userRoleService;

    @Autowired
    private IFileStorageService fileStorageService;

    @Override
    public List<UserVo> getUsers(UserQueryReq userQueryReq) {
        return userMapper.selectUsers(userQueryReq);
    }

    @Override
    public IPage<UserVo> getUsersByPage(UserQueryReq userQueryReq) {
        // 创建分页对象
        Page<UserVo> page = new Page<>(userQueryReq.getCurrent(), userQueryReq.getSize());
        // 执行分页查询
        return userMapper.selectUsersByPage(page, userQueryReq);
    }

    @Override
    public UserVo getUserById(Integer id) {
        return userMapper.selectUserById(id);
    }

    @Override
    public CurrentUserVo getCurrentUserById(Integer id) {
        return userMapper.selectCurrentUserById(id);
    }

    @Override
    public boolean addUser(UserDto userDto) {
        // 创建User实体
        User user = new User();
        user.setUsername(userDto.getUsername());
        user.setPhone(userDto.getPhone());
        user.setEmail(userDto.getEmail());
        user.setAvatar(userDto.getAvatar());
        user.setPassword("123456"); // 默认密码
        user.setStatus(userDto.getStatus() != null ? userDto.getStatus() : 1); // 默认启用状态
        user.setCreatedTime(LocalDateTime.now());
        user.setUpdatedTime(LocalDateTime.now());
        
        int result = userMapper.insert(user);
        
        if (result > 0) {
            // 获取用户ID
            Integer userId = user.getId();
            // 获取手机号尾号
            String phone = userDto.getPhone();
            String phoneSuffix = phone.substring(phone.length() - 4);

            // 默认创建消费者记录
            Consumer consumer = new Consumer();
            consumer.setUserId(userId);
            consumer.setNickname("生活家" + phoneSuffix);
            // 转换性别：男->1，女->2，其他->0
            Integer gender = "男".equals(userDto.getGender()) ? 1 : ("女".equals(userDto.getGender()) ? 2 : 0);
            consumer.setGender(gender);
            consumerService.save(consumer);
            
            // 插入默认的消费者角色关联记录
            UserRole consumerRole = new UserRole();
            consumerRole.setUserId(userId);
            consumerRole.setRoleId(Constants.ROLE_CONSUMER_ID);
            userRoleService.save(consumerRole);
            
            // 如果选择了农户角色，则创建农户记录和角色关联记录
            if (userDto.getRoleIds() != null) {
                for (Integer roleId : userDto.getRoleIds()) {
                    if (Constants.ROLE_FARMER_ID.equals(roleId)) {
                        // 创建农户记录
                        Farmer farmer = new Farmer();
                        farmer.setUserId(userId);
                        farmer.setStatus(Constants.FARMER_STATUS_PENDING); // 默认未认证
                        farmerService.save(farmer);
                        
                        // 插入农户角色关联记录
                        UserRole farmerRole = new UserRole();
                        farmerRole.setUserId(userId);
                        farmerRole.setRoleId(Constants.ROLE_FARMER_ID);
                        userRoleService.save(farmerRole);
                        break;
                    }
                }
            }
        }
        
        return result > 0;
    }

    @Override
    public boolean updateUser(UserDto userDto) {
        // 更新用户基本信息
        User existingUser = getById(userDto.getId());
        if (existingUser == null) {
            return false;
        }
        
        if (StringUtils.hasText(existingUser.getAvatar()) 
                && !existingUser.getAvatar().equals(userDto.getAvatar())) {
            fileStorageService.deleteFile(existingUser.getAvatar());
        }
        
        User user = convertToUser(userDto);
        int result = userMapper.updateUser(user);

        if (result > 0) {
            // 更新角色和扩展信息
            intelligentlyUpdateRolesAndExtensions(userDto);
        }

        return result > 0;
    }

    /**
     * 转换UserDto为User实体
     * @param userDto 用户信息
     * @return User实体
     */
    private User convertToUser(UserDto userDto) {
        User user = new User();
        user.setId(userDto.getId());
        user.setUsername(userDto.getUsername());
        user.setPhone(userDto.getPhone());
        user.setEmail(userDto.getEmail());
        user.setAvatar(userDto.getAvatar());
        user.setStatus(userDto.getStatus());
        user.setUpdatedTime(LocalDateTime.now());
        return user;
    }

    /**
     * 智能更新角色和扩展信息
     * @param userDto 用户信息
     */
    private void intelligentlyUpdateRolesAndExtensions(UserDto userDto) {
        // 获取用户当前的角色ID列表
        List<Integer> currentRoleIds = getCurrentUserRoleIds(userDto.getId());

        // 获取用户选择的角色ID列表
        List<Integer> selectedRoleIds = userDto.getRoleIds() != null ? userDto.getRoleIds() : new ArrayList<>();

        // 计算角色差异
        List<Integer> rolesToAdd = getRolesToAdd(currentRoleIds, selectedRoleIds);
        List<Integer> rolesToRemove = getRolesToRemove(currentRoleIds, selectedRoleIds);

        // 处理角色删除及相关扩展信息
        handleRoleRemovals(userDto.getId(), rolesToRemove);

        // 处理角色新增及相关扩展信息
        handleRoleAdditions(rolesToAdd, userDto);
    }

    /**
     * 获取用户当前的角色ID列表
     * @param userId 用户ID
     * @return 角色ID列表
     */
    private List<Integer> getCurrentUserRoleIds(Integer userId) {
        LambdaQueryWrapper<UserRole> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserRole::getUserId, userId)
                .select(UserRole::getRoleId);
        return userRoleService.list(wrapper)
                .stream()
                .map(UserRole::getRoleId)
                .collect(Collectors.toList());
    }

    /**
     * 获取需要添加的角色ID列表
     * @param current 当前角色ID列表
     * @param selected 选择的角色ID列表
     * @return 需要添加的角色ID列表
     */
    private List<Integer> getRolesToAdd(List<Integer> current, List<Integer> selected) {
        return selected.stream()
                .filter(roleId -> !current.contains(roleId))
                .collect(Collectors.toList());
    }

    /**
     * 获取需要删除的角色ID列表
     * @param current 当前角色ID列表
     * @param selected 选择的角色ID列表
     * @return 需要删除的角色ID列表
     */
    private List<Integer> getRolesToRemove(List<Integer> current, List<Integer> selected) {
        return current.stream()
                .filter(roleId -> !selected.contains(roleId))
                .collect(Collectors.toList());
    }

    /**
     * 处理角色删除及相关扩展信息
     * @param userId 用户ID
     * @param rolesToRemove 需要删除的角色ID列表
     */
    private void handleRoleRemovals(Integer userId, List<Integer> rolesToRemove) {
        if (rolesToRemove.isEmpty()) {
            return;
        }

        // 删除角色关联记录
        LambdaQueryWrapper<UserRole> deleteWrapper = new LambdaQueryWrapper<>();
        deleteWrapper.eq(UserRole::getUserId, userId)
                .in(UserRole::getRoleId, rolesToRemove);
        userRoleService.remove(deleteWrapper);

        // 根据删除的角色清理对应的扩展信息
        for (Integer roleId : rolesToRemove) {
            if (Constants.ROLE_CONSUMER_ID.equals(roleId)) {
                // 删除消费者记录
                LambdaQueryWrapper<Consumer> consumerWrapper = new LambdaQueryWrapper<>();
                consumerWrapper.eq(Consumer::getUserId, userId);
                consumerService.remove(consumerWrapper);
            } else if (Constants.ROLE_FARMER_ID.equals(roleId)) {
                // 删除农户记录
                LambdaQueryWrapper<Farmer> farmerWrapper = new LambdaQueryWrapper<>();
                farmerWrapper.eq(Farmer::getUserId, userId);
                farmerService.remove(farmerWrapper);
            } else if (Constants.ROLE_ADMIN_ID.equals(roleId) || Constants.ROLE_SUPER_ID.equals(roleId)) {
                // 删除管理员记录
                LambdaQueryWrapper<Admin> adminWrapper = new LambdaQueryWrapper<>();
                adminWrapper.eq(Admin::getUserId, userId);
                adminService.remove(adminWrapper);
            }
        }
    }

    /**
     * 处理角色新增及相关扩展信息
     * @param rolesToAdd 需要添加的角色ID列表
     * @param userDto 用户信息
     */
    private void handleRoleAdditions(List<Integer> rolesToAdd, UserDto userDto) {
        if (rolesToAdd.isEmpty()) {
            return;
        }

        for (Integer roleId : rolesToAdd) {
            // 创建角色关联记录
            createUserRole(userDto.getId(), roleId);

            // 创建对应的扩展信息
            if (Constants.ROLE_CONSUMER_ID.equals(roleId)) {
                createConsumer(userDto);
            } else if (Constants.ROLE_FARMER_ID.equals(roleId)) {
                createFarmer(userDto);
            } else if (Constants.ROLE_ADMIN_ID.equals(roleId) || Constants.ROLE_SUPER_ID.equals(roleId)) {
                createAdmin(roleId, userDto);
            }
        }
    }

    /**
     * 创建消费者记录
     * @param userDto 用户信息
     */
    private void createConsumer(UserDto userDto) {
        Consumer existingConsumer = consumerService.getOne(
                new LambdaQueryWrapper<Consumer>().eq(Consumer::getUserId, userDto.getId())
        );

        if (existingConsumer != null) {
            return;
        }

        String phone = userDto.getPhone();
        String phoneSuffix = phone.substring(phone.length() - 4);

        Consumer consumer = new Consumer();
        consumer.setUserId(userDto.getId());
        consumer.setNickname("生活家" + phoneSuffix);
        // 转换性别：男->1，女->2，其他->0
        Integer gender = "男".equals(userDto.getGender()) ? 1 : ("女".equals(userDto.getGender()) ? 2 : 0);
        consumer.setGender(gender);
        consumerService.save(consumer);
    }

    /**
     * 创建农户记录
     * @param userDto 用户信息
     */
    private void createFarmer(UserDto userDto) {
        // 检查是否已存在农户记录
        Farmer existingFarmer = farmerService.getOne(
                new LambdaQueryWrapper<Farmer>().eq(Farmer::getUserId, userDto.getId())
        );

        // 如果记录已存在，则不进行任何操作
        if (existingFarmer != null) {
            return;
        }

        Farmer farmer = new Farmer();
        farmer.setUserId(userDto.getId());
        farmer.setStatus(Constants.FARMER_STATUS_AUDITING); // 默认待审核

        farmerService.save(farmer);
    }

    /**
     * 创建管理员记录
     * @param roleId 角色ID
     * @param userDto 用户信息
     */
    private void createAdmin(Integer roleId, UserDto userDto) {
        // 检查是否已存在管理员记录
        Admin existingAdmin = adminService.getOne(
                new LambdaQueryWrapper<Admin>().eq(Admin::getUserId, userDto.getId())
        );

        if (existingAdmin != null) {
            return;
        }

        String phone = userDto.getPhone();
        String phoneSuffix = phone.substring(phone.length() - 4);

        Admin admin = new Admin();
        admin.setUserId(userDto.getId());
        admin.setRealName("管理员" + phoneSuffix);
        admin.setAdminLevel(Constants.ADMIN_LEVEL_SUPER);
        if (Constants.ROLE_ADMIN_ID.equals(roleId)) {
            admin.setAdminLevel(Constants.ADMIN_LEVEL_NORMAL);
        }
        admin.setStatus(Constants.STATUS_ENABLED);
        adminService.save(admin);
    }

    /**
     * 创建用户角色关联
     * @param userId 用户ID
     * @param roleId 角色ID
     */
    private void createUserRole(Integer userId, Integer roleId) {
        UserRole userRole = new UserRole();
        userRole.setUserId(userId);
        userRole.setRoleId(roleId);
        userRoleService.save(userRole);
    }

    @Override
    public boolean deleteUser(Integer id) {
        User user = userMapper.selectById(id);
        if (user != null) {
            user.setIsDeleted(1);
            user.setUpdatedTime(LocalDateTime.now());
            userMapper.updateById(user);
            return true;
        }
        return false;
    }
}
