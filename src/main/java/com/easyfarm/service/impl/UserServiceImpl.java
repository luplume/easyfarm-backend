package com.easyfarm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.easyfarm.entity.*;
import com.easyfarm.entity.dto.UpdateCurrentUserReq;
import com.easyfarm.entity.dto.UpdatePasswordReq;
import com.easyfarm.entity.dto.UserDto;
import com.easyfarm.entity.dto.UserQueryReq;
import com.easyfarm.entity.vo.CurrentUserVo;
import com.easyfarm.entity.vo.UserVo;
import com.easyfarm.mapper.UserMapper;
import com.easyfarm.service.*;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easyfarm.common.BusinessException;
import com.easyfarm.common.Constants;
import com.easyfarm.utils.UserContext;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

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

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public IPage<UserVo> getUsersByPage(UserQueryReq userQueryReq) {
        Page<UserVo> page = new Page<>(userQueryReq.getCurrent(), userQueryReq.getSize());
        return userMapper.selectUsersByPage(page, userQueryReq);
    }

    @Override
    public UserVo getUserById(Integer id) {
        return userMapper.selectUserById(id);
    }

    @Override
    public CurrentUserVo getCurrentUserInfo() throws BusinessException {
        Integer userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException(201, "用户未登录");
        }

        CurrentUserVo userVo = userMapper.selectCurrentUserById(userId);
        if (userVo == null) {
            throw new BusinessException(201, "用户不存在");
        }

        return userVo;
    }

    @Override
    public void addUser(UserDto userDto) {
        LambdaQueryWrapper<User> usernameWrapper = new LambdaQueryWrapper<>();
        usernameWrapper.eq(User::getUsername, userDto.getUsername());
        if (this.count(usernameWrapper) > 0) {
            throw new BusinessException(201, "用户名已存在");
        }

        LambdaQueryWrapper<User> phoneWrapper = new LambdaQueryWrapper<>();
        phoneWrapper.eq(User::getPhone, userDto.getPhone());
        if (this.count(phoneWrapper) > 0) {
            throw new BusinessException(201, "手机号已被注册");
        }

        User user = new User();
        user.setUsername(userDto.getUsername());
        user.setPhone(userDto.getPhone());
        user.setEmail(userDto.getEmail());
        user.setAvatar(userDto.getAvatar());
        user.setPassword(passwordEncoder.encode("123456"));
        user.setStatus(userDto.getStatus() != null ? userDto.getStatus() : 1);
        user.setCreatedTime(LocalDateTime.now());
        user.setUpdatedTime(LocalDateTime.now());
        user.setIsDeleted(0);
        
        if (!this.save(user)) {
            throw new BusinessException(201, "用户创建失败");
        }
        
        Integer userId = user.getId();
        String phone = userDto.getPhone();
        String phoneSuffix = phone.substring(phone.length() - 4);

        Consumer consumer = new Consumer();
        consumer.setUserId(userId);
        consumer.setNickname("生活家" + phoneSuffix);
        Integer gender = "男".equals(userDto.getGender()) ? 1 : ("女".equals(userDto.getGender()) ? 2 : 0);
        consumer.setGender(gender);
        consumerService.save(consumer);
        
        UserRole consumerRole = new UserRole();
        consumerRole.setUserId(userId);
        consumerRole.setRoleId(Constants.ROLE_CONSUMER_ID);
        userRoleService.save(consumerRole);
        
        if (userDto.getRoleIds() != null) {
            for (Integer roleId : userDto.getRoleIds()) {
                if (Constants.ROLE_FARMER_ID.equals(roleId)) {
                    Farmer farmer = new Farmer();
                    farmer.setUserId(userId);
                    farmer.setStatus(Constants.FARMER_STATUS_AUDITING);
                    farmerService.save(farmer);
                    
                    UserRole farmerRole = new UserRole();
                    farmerRole.setUserId(userId);
                    farmerRole.setRoleId(Constants.ROLE_FARMER_ID);
                    userRoleService.save(farmerRole);
                    break;
                }
            }
        }
    }

    @Override
    public void updateUser(UserDto userDto) {
        User existingUser = this.getById(userDto.getId());
        if (existingUser == null) {
            throw new BusinessException(201, "用户不存在");
        }
        
        if (StringUtils.hasText(userDto.getUsername()) && !userDto.getUsername().equals(existingUser.getUsername())) {
            LambdaQueryWrapper<User> usernameWrapper = new LambdaQueryWrapper<>();
            usernameWrapper.eq(User::getUsername, userDto.getUsername())
                    .ne(User::getId, userDto.getId());
            if (this.count(usernameWrapper) > 0) {
                throw new BusinessException(201, "用户名已存在");
            }
        }

        if (StringUtils.hasText(userDto.getPhone()) && !userDto.getPhone().equals(existingUser.getPhone())) {
            LambdaQueryWrapper<User> phoneWrapper = new LambdaQueryWrapper<>();
            phoneWrapper.eq(User::getPhone, userDto.getPhone())
                    .ne(User::getId, userDto.getId());
            if (this.count(phoneWrapper) > 0) {
                throw new BusinessException(201, "手机号已被其他用户使用");
            }
        }
        
        if (StringUtils.hasText(existingUser.getAvatar()) 
                && !existingUser.getAvatar().equals(userDto.getAvatar())) {
            fileStorageService.deleteFile(existingUser.getAvatar());
        }
        
        User user = new User();
        user.setId(userDto.getId());
        user.setUsername(userDto.getUsername());
        user.setPhone(userDto.getPhone());
        user.setEmail(userDto.getEmail());
        user.setAvatar(userDto.getAvatar());
        user.setStatus(userDto.getStatus());
        user.setUpdatedTime(LocalDateTime.now());
        
        int result = userMapper.updateUser(user);
        if (result <= 0) {
            throw new BusinessException(201, "用户信息更新失败");
        }

        intelligentlyUpdateRolesAndExtensions(userDto);
    }

    @Override
    public void updateCurrentUser(UpdateCurrentUserReq req) throws BusinessException {
        Integer userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException(201, "用户未登录");
        }

        User currentUser = this.getById(userId);
        if (currentUser == null) {
            throw new BusinessException(201, "用户不存在");
        }

        if (StringUtils.hasText(req.getUsername()) && !req.getUsername().equals(currentUser.getUsername())) {
            LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(User::getUsername, req.getUsername());
            queryWrapper.ne(User::getId, userId);
            if (this.count(queryWrapper) > 0) {
                throw new BusinessException(201, "用户名已存在");
            }
        }

        BeanUtils.copyProperties(req, currentUser);
        currentUser.setUpdatedTime(LocalDateTime.now());

        boolean updated = this.updateById(currentUser);
        if (!updated) {
            throw new BusinessException(201, "用户信息修改失败");
        }
    }

    @Override
    public void updatePassword(UpdatePasswordReq req) throws BusinessException {
        Integer userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException(201, "用户未登录");
        }

        User user = this.getById(userId);
        if (user == null) {
            throw new BusinessException(201, "用户不存在");
        }

        if (!passwordEncoder.matches(req.getOldPassword(), user.getPassword())) {
            throw new BusinessException(201, "旧密码错误");
        }

        user.setPassword(passwordEncoder.encode(req.getNewPassword()));
        user.setUpdatedTime(LocalDateTime.now());

        boolean updated = this.updateById(user);
        if (!updated) {
            throw new BusinessException(201, "密码修改失败");
        }
    }

    /**
     * 智能更新用户角色和扩展信息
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

        LambdaQueryWrapper<UserRole> deleteWrapper = new LambdaQueryWrapper<>();
        deleteWrapper.eq(UserRole::getUserId, userId)
                .in(UserRole::getRoleId, rolesToRemove);
        userRoleService.remove(deleteWrapper);

        // 根据删除的角色清理对应的扩展信息
        for (Integer roleId : rolesToRemove) {
            if (Constants.ROLE_CONSUMER_ID.equals(roleId)) {
                LambdaQueryWrapper<Consumer> consumerWrapper = new LambdaQueryWrapper<>();
                consumerWrapper.eq(Consumer::getUserId, userId);
                consumerService.remove(consumerWrapper);
            } else if (Constants.ROLE_FARMER_ID.equals(roleId)) {
                LambdaQueryWrapper<Farmer> farmerWrapper = new LambdaQueryWrapper<>();
                farmerWrapper.eq(Farmer::getUserId, userId);
                farmerService.remove(farmerWrapper);
            } else if (Constants.ROLE_ADMIN_ID.equals(roleId) || Constants.ROLE_SUPER_ID.equals(roleId)) {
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
        Integer gender = "男".equals(userDto.getGender()) ? 1 : ("女".equals(userDto.getGender()) ? 2 : 0);
        consumer.setGender(gender);
        consumerService.save(consumer);
    }

    /**
     * 创建农户记录
     * @param userDto 用户信息
     */
    private void createFarmer(UserDto userDto) {
        Farmer existingFarmer = farmerService.getOne(
                new LambdaQueryWrapper<Farmer>().eq(Farmer::getUserId, userDto.getId())
        );

        if (existingFarmer != null) {
            return;
        }

        Farmer farmer = new Farmer();
        farmer.setUserId(userDto.getId());
        farmer.setStatus(Constants.FARMER_STATUS_AUDITING);
        farmerService.save(farmer);
    }

    /**
     * 创建管理员记录
     * @param roleId 角色ID
     * @param userDto 用户信息
     */
    private void createAdmin(Integer roleId, UserDto userDto) {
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
    public void deleteUser(Integer id) {
        User user = this.getById(id);
        if (user == null) {
            throw new BusinessException(201, "用户不存在");
        }
        user.setIsDeleted(1);
        user.setUpdatedTime(LocalDateTime.now());
        this.updateById(user);
    }
}
