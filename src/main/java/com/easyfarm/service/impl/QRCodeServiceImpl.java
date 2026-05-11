package com.easyfarm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.easyfarm.common.BusinessException;
import com.easyfarm.entity.Traceability;
import com.easyfarm.mapper.TraceabilityMapper;
import com.easyfarm.service.IFileStorageService;
import com.easyfarm.service.IQRCodeService;
import com.easyfarm.utils.QRCodeUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class QRCodeServiceImpl implements IQRCodeService {

    private static final Logger logger = LoggerFactory.getLogger(QRCodeServiceImpl.class);

    @Autowired
    private TraceabilityMapper traceabilityMapper;

    @Autowired
    private IFileStorageService fileStorageService;

    @Value("${server.base-url:http://localhost:8080}")
    private String baseUrl;

    @Value("${server.app-url:http://localhost:8888}")
    private String appUrl;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String generateTraceQRCode(Integer traceabilityId) {
        Traceability traceability = traceabilityMapper.selectById(traceabilityId);
        if (traceability == null) {
            throw new BusinessException(201, "溯源信息不存在");
        }

        String traceCode = traceability.getTraceCode();
        if (traceCode == null || traceCode.isEmpty()) {
            throw new BusinessException(201, "溯源码不存在");
        }

        try {
            String qrContent = QRCodeUtil.generateAppQRCodeContent(traceCode, appUrl);
            byte[] qrCodeBytes = QRCodeUtil.generateQRCode(qrContent);

            String fileName = "qrcode_" + traceCode + ".png";
            String qrCodeUrl = fileStorageService.uploadFile(qrCodeBytes, fileName, "qrcodes");

            traceability.setQrCodeUrl(qrCodeUrl);
            traceability.setUpdatedTime(LocalDateTime.now());
            traceabilityMapper.updateById(traceability);

            logger.info("溯源二维码生成成功: traceCode={}, qrCodeUrl={}", traceCode, qrCodeUrl);
            return qrCodeUrl;

        } catch (Exception e) {
            logger.error("生成溯源二维码失败: traceCode={}, error={}", traceCode, e.getMessage(), e);
            throw new BusinessException(201, "生成二维码失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public List<String> batchGenerateQRCode(List<Integer> traceabilityIds) {
        List<String> results = new ArrayList<>();
        for (Integer id : traceabilityIds) {
            try {
                String qrCodeUrl = generateTraceQRCode(id);
                results.add(qrCodeUrl);
            } catch (Exception e) {
                logger.error("批量生成二维码失败: id={}, error={}", id, e.getMessage());
                results.add(null);
            }
        }
        return results;
    }

    @Override
    public byte[] getQRCodeImage(String traceCode) {
        LambdaQueryWrapper<Traceability> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Traceability::getTraceCode, traceCode);
        Traceability traceability = traceabilityMapper.selectOne(wrapper);

        if (traceability == null) {
            throw new BusinessException(201, "溯源码不存在");
        }

        String qrCodeUrl = traceability.getQrCodeUrl();
        if (qrCodeUrl == null || qrCodeUrl.isEmpty()) {
            String qrContent = QRCodeUtil.generateAppQRCodeContent(traceCode, appUrl);
            return QRCodeUtil.generateQRCode(qrContent);
        }

        return QRCodeUtil.generateQRCode(QRCodeUtil.generateAppQRCodeContent(traceCode, appUrl));
    }

    @Override
    public void deleteQRCode(String qrCodeUrl) {
        if (qrCodeUrl != null && !qrCodeUrl.isEmpty()) {
            try {
                fileStorageService.deleteFile(qrCodeUrl);
                logger.info("二维码文件删除成功: {}", qrCodeUrl);
            } catch (Exception e) {
                logger.error("删除二维码文件失败: {}", qrCodeUrl, e);
            }
        }
    }
}
