package com.easyfarm.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.easyfarm.common.Result;
import com.easyfarm.entity.dto.*;
import com.easyfarm.entity.vo.TraceabilityVO;
import com.easyfarm.service.IQRCodeService;
import com.easyfarm.service.ITraceScanLogService;
import com.easyfarm.service.ITraceabilityService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/traces")
@Tag(name = "溯源管理", description = "溯源信息相关的API")
public class TraceabilityController {

    @Autowired
    private ITraceabilityService traceabilityService;

    @Autowired
    private IQRCodeService qrCodeService;

    @Autowired
    private ITraceScanLogService traceScanLogService;

    @GetMapping
    @Operation(summary = "分页查询溯源信息列表", description = "分页查询溯源信息列表接口")
    public Result<IPage<TraceabilityVO>> page(@Valid TraceabilityQueryReq queryReq) {
        IPage<TraceabilityVO> result = traceabilityService.getTraceabilityPage(queryReq);
        return Result.success(result);
    }

    @GetMapping("/{id}")
    @Operation(summary = "根据ID查询溯源信息", description = "根据ID查询溯源详细信息接口")
    public Result<TraceabilityVO> getById(
            @Parameter(description = "溯源ID") @PathVariable Integer id) {
        TraceabilityVO traceability = traceabilityService.getTraceabilityById(id);
        return Result.success(traceability);
    }

    @GetMapping("/code/{traceCode}")
    @Operation(summary = "根据溯源码查询溯源信息", description = "根据溯源码查询溯源详细信息接口")
    public Result<TraceabilityVO> getByCode(
            @Parameter(description = "溯源码") @PathVariable String traceCode) {
        TraceabilityVO traceability = traceabilityService.getTraceabilityByCode(traceCode);
        return Result.success(traceability);
    }

    @PostMapping
    @Operation(summary = "新增溯源信息", description = "新增溯源信息接口")
    public Result<Void> create(@Valid @RequestBody TraceabilityCreateReq createReq) {
        traceabilityService.createTraceability(createReq);
        return Result.success();
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新溯源信息", description = "更新溯源信息接口")
    public Result<Void> update(
            @Parameter(description = "溯源ID") @PathVariable Integer id,
            @Valid @RequestBody TraceabilityUpdateReq updateReq) {
        updateReq.setId(id);
        traceabilityService.updateTraceability(updateReq);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除溯源信息", description = "删除溯源信息接口")
    public Result<Void> delete(
            @Parameter(description = "溯源ID") @PathVariable Integer id) {
        traceabilityService.deleteTraceability(id);
        return Result.success();
    }

    @PostMapping("/{id}/submit")
    @Operation(summary = "提交审核", description = "提交溯源信息审核接口")
    public Result<Void> submitForAudit(
            @Parameter(description = "溯源ID") @PathVariable Integer id) {
        traceabilityService.submitForAudit(id);
        return Result.success();
    }

    @PostMapping("/audit")
    @Operation(summary = "审核溯源信息", description = "审核溯源信息接口")
    public Result<Void> audit(@Valid @RequestBody TraceabilityAuditReq auditReq) {
        traceabilityService.auditTraceability(auditReq);
        return Result.success();
    }

    @PostMapping("/{id}/publish")
    @Operation(summary = "发布溯源信息", description = "发布溯源信息接口")
    public Result<Void> publish(
            @Parameter(description = "溯源ID") @PathVariable Integer id) {
        traceabilityService.publishTraceability(id);
        return Result.success();
    }

    @PostMapping("/{id}/offline")
    @Operation(summary = "下架溯源信息", description = "下架溯源信息接口")
    public Result<Void> offline(
            @Parameter(description = "溯源ID") @PathVariable Integer id) {
        traceabilityService.offlineTraceability(id);
        return Result.success();
    }

    @PostMapping("/{id}/qrcode")
    @Operation(summary = "生成溯源二维码", description = "生成溯源二维码接口")
    public Result<Map<String, String>> generateQRCode(
            @Parameter(description = "溯源ID") @PathVariable Integer id) {
        String qrCodeUrl = qrCodeService.generateTraceQRCode(id);
        Map<String, String> result = new HashMap<>();
        result.put("qrCodeUrl", qrCodeUrl);
        return Result.success(result);
    }

    @PostMapping("/qrcode/batch")
    @Operation(summary = "批量生成溯源二维码", description = "批量生成溯源二维码接口")
    public Result<List<String>> batchGenerateQRCode(
            @RequestBody List<Integer> ids) {
        List<String> results = qrCodeService.batchGenerateQRCode(ids);
        return Result.success(results);
    }

    @GetMapping("/{id}/qrcode/download")
    @Operation(summary = "下载溯源二维码", description = "下载溯源二维码图片接口")
    public ResponseEntity<byte[]> downloadQRCode(
            @Parameter(description = "溯源ID") @PathVariable Integer id) {
        TraceabilityVO traceability = traceabilityService.getTraceabilityById(id);
        byte[] qrCodeBytes = qrCodeService.getQRCodeImage(traceability.getTraceCode());

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.IMAGE_PNG);
        headers.setContentDispositionFormData("attachment", 
            "qrcode_" + traceability.getTraceCode() + ".png");

        return ResponseEntity.ok()
                .headers(headers)
                .body(qrCodeBytes);
    }

    @GetMapping("/scan/{traceCode}")
    @Operation(summary = "扫描溯源码查询", description = "扫描二维码查询溯源信息接口")
    public Result<TraceabilityVO> scanTraceCode(
            @Parameter(description = "溯源码") @PathVariable String traceCode,
            HttpServletRequest request) {
        TraceabilityVO traceability = traceabilityService.getTraceabilityByCode(traceCode);
        
        String scanIp = getClientIp(request);
        String userAgent = request.getHeader("User-Agent");
        traceScanLogService.logScan(traceability.getId(), traceCode, scanIp, userAgent);
        
        return Result.success(traceability);
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
}
