package com.easyfarm.controller;

import com.easyfarm.common.Result;
import com.easyfarm.entity.dto.FileUploadReq;
import com.easyfarm.entity.vo.FileUploadVo;
import com.easyfarm.service.IFileStorageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Tag(name = "文件上传", description = "文件上传相关接口")
@RestController
@RequestMapping("/api/upload")
@RequiredArgsConstructor
public class FileUploadController {

    private final IFileStorageService fileStorageService;

    @Operation(summary = "单个文件上传")
    @PostMapping
    public Result<FileUploadVo> uploadFile(@ModelAttribute FileUploadReq req) {
        
        String fileUrl = fileStorageService.uploadFile(req.getFile(), req.getDirectory());
        
        FileUploadVo vo = new FileUploadVo();
        vo.setUrl(fileUrl);
        vo.setFilename(req.getFile().getOriginalFilename());
        vo.setSize(req.getFile().getSize());
        
        return Result.success("文件上传成功", vo);
    }

    @Operation(summary = "图片上传")
    @PostMapping("/image")
    public Result<Map<String, String>> uploadImage(
            @Parameter(description = "上传的图片") @RequestParam("file") MultipartFile file,
            @Parameter(description = "存储目录") @RequestParam(value = "directory", defaultValue = "images") String directory) {
        
        String fileUrl = fileStorageService.uploadFile(file, directory);
        
        Map<String, String> result = new HashMap<>();
        result.put("url", fileUrl);
        result.put("filename", file.getOriginalFilename());
        result.put("size", String.valueOf(file.getSize()));
        
        return Result.success("图片上传成功", result);
    }

    @Operation(summary = "富文本编辑器图片上传")
    @PostMapping("/wang-editor")
    public Map<String, Object> uploadWangEditor(
            @Parameter(description = "上传的图片") @RequestParam("file") MultipartFile file) {
        
        String fileUrl = fileStorageService.uploadFile(file, "editor");
        
        Map<String, Object> result = new HashMap<>();
        result.put("errno", 0);
        
        Map<String, Object> data = new HashMap<>();
        data.put("url", fileUrl);
        data.put("alt", file.getOriginalFilename());
        
        result.put("data", data);
        
        return result;
    }

    @Operation(summary = "多文件上传")
    @PostMapping("/batch")
    public Result<List<Map<String, String>>> uploadFiles(
            @Parameter(description = "上传的文件列表") @RequestParam("files") MultipartFile[] files,
            @Parameter(description = "存储目录") @RequestParam(value = "directory", defaultValue = "common") String directory) {
        
        List<Map<String, String>> results = new ArrayList<>();
        
        for (MultipartFile file : files) {
            String fileUrl = fileStorageService.uploadFile(file, directory);
            
            Map<String, String> fileInfo = new HashMap<>();
            fileInfo.put("url", fileUrl);
            fileInfo.put("filename", file.getOriginalFilename());
            fileInfo.put("size", String.valueOf(file.getSize()));
            
            results.add(fileInfo);
        }
        
        return Result.success("文件上传成功", results);
    }

    @Operation(summary = "删除文件")
    @DeleteMapping
    public Result<Void> deleteFile(
            @Parameter(description = "文件URL") @RequestParam("fileUrl") String fileUrl) {
        
        fileStorageService.deleteFile(fileUrl);
        return Result.success("文件删除成功");
    }
}
