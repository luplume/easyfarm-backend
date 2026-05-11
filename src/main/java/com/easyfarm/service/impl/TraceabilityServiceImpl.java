package com.easyfarm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.easyfarm.common.BusinessException;
import com.easyfarm.common.Constants;
import com.easyfarm.entity.*;
import com.easyfarm.entity.dto.*;
import com.easyfarm.entity.vo.TraceabilityVO;
import com.easyfarm.entity.vo.TraceOriginVO;
import com.easyfarm.entity.vo.TracePlantVO;
import com.easyfarm.mapper.TraceabilityMapper;
import com.easyfarm.security.UserContext;
import com.easyfarm.service.*;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easyfarm.utils.UrlUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class TraceabilityServiceImpl extends ServiceImpl<TraceabilityMapper, Traceability> implements ITraceabilityService {

    @Autowired
    private ITraceOriginService traceOriginService;

    @Autowired
    private ITracePlantService tracePlantService;

    @Autowired
    private IFarmerService farmerService;

    @Autowired
    private IProductService productService;

    @Autowired
    private IUserRoleService userRoleService;

    @Autowired
    @Lazy
    private IQRCodeService qrCodeService;

    @Override
    public IPage<TraceabilityVO> getTraceabilityPage(TraceabilityQueryReq queryReq) {
        Page<TraceabilityVO> page = new Page<>(queryReq.getCurrent(), queryReq.getSize());

        String currentRole = queryReq.getCurrentRole();
        Integer userId = UserContext.getUserId();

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
        }

        IPage<TraceabilityVO> result = baseMapper.selectTraceabilityPage(page, queryReq);

        for (TraceabilityVO vo : result.getRecords()) {
            vo.setQrCodeUrl(UrlUtils.getFullUrl(vo.getQrCodeUrl()));

            TraceOrigin origin = traceOriginService.getByTraceabilityId(vo.getId());
            if (origin != null) {
                TraceOriginVO originVO = new TraceOriginVO();
                BeanUtils.copyProperties(origin, originVO);
                originVO.setOriginImages(processOriginImages(originVO.getOriginImages()));
                vo.setOrigin(originVO);
            }

            TracePlant plant = tracePlantService.getByTraceabilityId(vo.getId());
            if (plant != null) {
                TracePlantVO plantVO = new TracePlantVO();
                BeanUtils.copyProperties(plant, plantVO);
                vo.setPlant(plantVO);
            }
        }

        return result;
    }

    @Override
    public TraceabilityVO getTraceabilityById(Integer id) {
        TraceabilityVO vo = baseMapper.selectTraceabilityById(id);
        if (vo == null) {
            throw new BusinessException(201, "溯源信息不存在");
        }

        vo.setQrCodeUrl(UrlUtils.getFullUrl(vo.getQrCodeUrl()));

        TraceOrigin origin = traceOriginService.getByTraceabilityId(id);
        if (origin != null) {
            TraceOriginVO originVO = new TraceOriginVO();
            BeanUtils.copyProperties(origin, originVO);
            originVO.setOriginImages(processOriginImages(originVO.getOriginImages()));
            vo.setOrigin(originVO);
        }

        TracePlant plant = tracePlantService.getByTraceabilityId(id);
        if (plant != null) {
            TracePlantVO plantVO = new TracePlantVO();
            BeanUtils.copyProperties(plant, plantVO);
            vo.setPlant(plantVO);
        }

        return vo;
    }

    @Override
    public TraceabilityVO getTraceabilityByCode(String traceCode) {
        LambdaQueryWrapper<Traceability> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Traceability::getTraceCode, traceCode);
        Traceability traceability = getOne(wrapper);

        if (traceability == null) {
            throw new BusinessException(201, "溯源码不存在");
        }

        if (!traceability.getStatus().equals(Constants.TRACE_STATUS_PUBLISHED)) {
            throw new BusinessException(201, "该溯源信息尚未发布，无法查询");
        }

        return getTraceabilityById(traceability.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createTraceability(TraceabilityCreateReq createReq) {
        Integer userId = UserContext.getUserId();
        Integer farmerId = getFarmerIdByUserId(userId);
        if (farmerId == null) {
            throw new BusinessException(201, "您不是农户，无法创建溯源信息");
        }

        Product product = productService.getById(createReq.getProductId());
        if (product == null) {
            throw new BusinessException(201, "商品不存在");
        }

        if (!product.getFarmerId().equals(farmerId)) {
            throw new BusinessException(201, "您无权为此商品创建溯源信息");
        }

        LambdaQueryWrapper<Traceability> existWrapper = new LambdaQueryWrapper<>();
        existWrapper.eq(Traceability::getProductId, createReq.getProductId());
        long count = count(existWrapper);
        if (count > 0) {
            throw new BusinessException(201, "该商品已录入溯源信息");
        }

        Traceability traceability = new Traceability();
        BeanUtils.copyProperties(createReq, traceability);

        String traceCode = generateTraceCode();
        traceability.setTraceCode(traceCode);
        traceability.setFarmerId(farmerId);
        traceability.setStatus(Constants.TRACE_STATUS_DRAFT);
        traceability.setAuditStatus(Constants.TRACE_AUDIT_STATUS_PENDING);
        traceability.setCreatedTime(LocalDateTime.now());
        traceability.setUpdatedTime(LocalDateTime.now());

        save(traceability);

        if (createReq.getOrigin() != null) {
            TraceOrigin origin = new TraceOrigin();
            BeanUtils.copyProperties(createReq.getOrigin(), origin);
            origin.setTraceabilityId(traceability.getId());
            origin.setCreatedTime(LocalDateTime.now());
            origin.setUpdatedTime(LocalDateTime.now());
            traceOriginService.save(origin);
        }

        if (createReq.getPlant() != null) {
            TracePlant plant = new TracePlant();
            BeanUtils.copyProperties(createReq.getPlant(), plant);
            plant.setTraceabilityId(traceability.getId());
            plant.setCreatedTime(LocalDateTime.now());
            plant.setUpdatedTime(LocalDateTime.now());
            tracePlantService.save(plant);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateTraceability(TraceabilityUpdateReq updateReq) {
        Traceability existing = getById(updateReq.getId());
        if (existing == null) {
            throw new BusinessException(201, "溯源信息不存在");
        }

        checkTraceabilityPermission(existing.getFarmerId());

        if (!existing.getStatus().equals(Constants.TRACE_STATUS_DRAFT)) {
            throw new BusinessException(201, "只能修改草稿状态的溯源信息");
        }

        BeanUtils.copyProperties(updateReq, existing, "id", "traceCode", "productId", "farmerId", "status", "auditStatus", "createdTime");
        existing.setUpdatedTime(LocalDateTime.now());
        updateById(existing);

        if (updateReq.getOrigin() != null) {
            traceOriginService.deleteByTraceabilityId(existing.getId());
            TraceOrigin origin = new TraceOrigin();
            BeanUtils.copyProperties(updateReq.getOrigin(), origin);
            origin.setTraceabilityId(existing.getId());
            origin.setCreatedTime(LocalDateTime.now());
            origin.setUpdatedTime(LocalDateTime.now());
            traceOriginService.save(origin);
        }

        if (updateReq.getPlant() != null) {
            tracePlantService.deleteByTraceabilityId(existing.getId());
            TracePlant plant = new TracePlant();
            BeanUtils.copyProperties(updateReq.getPlant(), plant);
            plant.setTraceabilityId(existing.getId());
            plant.setCreatedTime(LocalDateTime.now());
            plant.setUpdatedTime(LocalDateTime.now());
            tracePlantService.save(plant);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteTraceability(Integer id) {
        Traceability traceability = getById(id);
        if (traceability == null) {
            throw new BusinessException(201, "溯源信息不存在");
        }

        checkTraceabilityPermission(traceability.getFarmerId());

        if (!traceability.getStatus().equals(Constants.TRACE_STATUS_DRAFT)) {
            throw new BusinessException(201, "只能删除草稿状态的溯源信息");
        }

        traceOriginService.deleteByTraceabilityId(id);
        tracePlantService.deleteByTraceabilityId(id);
        removeById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitForAudit(Integer id) {
        Traceability traceability = getById(id);
        if (traceability == null) {
            throw new BusinessException(201, "溯源信息不存在");
        }

        checkTraceabilityPermission(traceability.getFarmerId());

        if (!traceability.getStatus().equals(Constants.TRACE_STATUS_DRAFT)) {
            throw new BusinessException(201, "只能提交草稿状态的溯源信息");
        }

        TraceOrigin origin = traceOriginService.getByTraceabilityId(id);
        TracePlant plant = tracePlantService.getByTraceabilityId(id);

        if (origin == null || plant == null) {
            throw new BusinessException(201, "请完善产地信息和种植信息后再提交");
        }

        traceability.setAuditStatus(Constants.TRACE_AUDIT_STATUS_PENDING);
        traceability.setUpdatedTime(LocalDateTime.now());
        updateById(traceability);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void auditTraceability(TraceabilityAuditReq auditReq) {
        Integer userId = UserContext.getUserId();
        List<Integer> roleIds = getUserRoleIds(userId);

        if (!roleIds.contains(Constants.ROLE_SUPER_ID) && !roleIds.contains(Constants.ROLE_ADMIN_ID)) {
            throw new BusinessException(403, "无权限审核");
        }

        Traceability traceability = getById(auditReq.getId());
        if (traceability == null) {
            throw new BusinessException(201, "溯源信息不存在");
        }

        if (!traceability.getAuditStatus().equals(Constants.TRACE_AUDIT_STATUS_PENDING)) {
            throw new BusinessException(201, "只能审核待审核状态的溯源信息");
        }

        traceability.setAuditStatus(auditReq.getAuditStatus());
        traceability.setAuditRemark(auditReq.getAuditRemark());
        traceability.setUpdatedTime(LocalDateTime.now());

        if (auditReq.getAuditStatus().equals(Constants.TRACE_AUDIT_STATUS_APPROVED)) {
            traceability.setStatus(Constants.TRACE_STATUS_PUBLISHED);
            
            try {
                String qrCodeUrl = qrCodeService.generateTraceQRCode(traceability.getId());
                traceability.setQrCodeUrl(qrCodeUrl);
            } catch (Exception e) {
                throw new BusinessException(201, "审核通过但生成二维码失败: " + e.getMessage());
            }
        }

        updateById(traceability);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void publishTraceability(Integer id) {
        Traceability traceability = getById(id);
        if (traceability == null) {
            throw new BusinessException(201, "溯源信息不存在");
        }

        checkTraceabilityPermission(traceability.getFarmerId());

        if (!traceability.getStatus().equals(Constants.TRACE_STATUS_OFFLINE)) {
            throw new BusinessException(201, "只能发布已下架状态的溯源信息");
        }

        if (!traceability.getAuditStatus().equals(Constants.TRACE_AUDIT_STATUS_APPROVED)) {
            throw new BusinessException(201, "只能发布审核通过的溯源信息");
        }

        traceability.setStatus(Constants.TRACE_STATUS_PUBLISHED);
        traceability.setUpdatedTime(LocalDateTime.now());
        updateById(traceability);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void offlineTraceability(Integer id) {
        Traceability traceability = getById(id);
        if (traceability == null) {
            throw new BusinessException(201, "溯源信息不存在");
        }

        checkTraceabilityPermission(traceability.getFarmerId());

        if (!traceability.getStatus().equals(Constants.TRACE_STATUS_PUBLISHED)) {
            throw new BusinessException(201, "只能下架已发布状态的溯源信息");
        }

        traceability.setStatus(Constants.TRACE_STATUS_OFFLINE);
        traceability.setUpdatedTime(LocalDateTime.now());
        updateById(traceability);
    }

    private void checkTraceabilityPermission(Integer traceabilityFarmerId) {
        Integer userId = UserContext.getUserId();
        List<Integer> roleIds = getUserRoleIds(userId);

        if (roleIds.contains(Constants.ROLE_SUPER_ID) || roleIds.contains(Constants.ROLE_ADMIN_ID)) {
            return;
        }

        if (roleIds.contains(Constants.ROLE_FARMER_ID)) {
            Integer farmerId = getFarmerIdByUserId(userId);
            if (farmerId == null || !farmerId.equals(traceabilityFarmerId)) {
                throw new BusinessException(201, "您无权操作此溯源信息");
            }
            return;
        }

        throw new BusinessException(201, "您无权操作此溯源信息");
    }

    private List<Integer> getUserRoleIds(Integer userId) {
        LambdaQueryWrapper<UserRole> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserRole::getUserId, userId)
                .select(UserRole::getRoleId);
        return userRoleService.list(wrapper)
                .stream()
                .map(UserRole::getRoleId)
                .collect(Collectors.toList());
    }

    private Integer getFarmerIdByUserId(Integer userId) {
        LambdaQueryWrapper<Farmer> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Farmer::getUserId, userId)
                .select(Farmer::getId);
        Farmer farmer = farmerService.getOne(wrapper);
        return farmer != null ? farmer.getId() : null;
    }

    private String generateTraceCode() {
        String prefix = Constants.TRACE_CODE_PREFIX + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String maxCode = baseMapper.selectMaxTraceCodeByPrefix(prefix);
        return generateNextCode(prefix, maxCode);
    }

    private String generateNextCode(String prefix, String maxCode) {
        int nextSeq = 1;
        if (StringUtils.hasText(maxCode) && maxCode.length() > prefix.length()) {
            try {
                String seqStr = maxCode.substring(prefix.length());
                nextSeq = Integer.parseInt(seqStr) + 1;
            } catch (NumberFormatException e) {
                nextSeq = 1;
            }
        }
        return prefix + String.format("%04d", nextSeq);
    }

    private String processOriginImages(String originImages) {
        if (!StringUtils.hasText(originImages)) {
            return originImages;
        }
        
        try {
            String cleaned = originImages.trim();
            if (cleaned.startsWith("[") && cleaned.endsWith("]")) {
                cleaned = cleaned.substring(1, cleaned.length() - 1);
            }
            
            if (cleaned.isEmpty()) {
                return originImages;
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
            return originImages;
        }
    }
}
