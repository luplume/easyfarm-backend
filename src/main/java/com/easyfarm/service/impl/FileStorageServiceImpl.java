package com.easyfarm.service.impl;

import com.easyfarm.common.BusinessException;
import com.easyfarm.config.FileStorageProperties;
import com.easyfarm.service.IFileStorageService;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class FileStorageServiceImpl implements IFileStorageService {

    private final FileStorageProperties properties;
    private Path rootLocation;

    @PostConstruct
    public void init() {
        this.rootLocation = Paths.get(properties.getUploadPath()).toAbsolutePath().normalize();
        try {
            Files.createDirectories(rootLocation);
            log.info("文件存储目录初始化成功: {}", rootLocation);
        } catch (IOException e) {
            throw new RuntimeException("无法创建文件存储目录: " + rootLocation, e);
        }
    }

    @Override
    public String uploadFile(MultipartFile file, String directory) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("上传文件不能为空");
        }

        if (file.getSize() > properties.getMaxSize()) {
            throw new BusinessException("文件大小超过限制，最大允许: " + (properties.getMaxSize() / 1024 / 1024) + "MB");
        }

        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || originalFilename.isEmpty()) {
            originalFilename = "unknown";
        }

        String extension = getFileExtension(originalFilename);
        if (!isAllowedExtension(extension)) {
            throw new BusinessException("不支持的文件类型: " + extension);
        }

        String newFilename = generateFileName(originalFilename);
        String datePath = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        
        Path targetDir = rootLocation.resolve(directory).resolve(datePath);
        try {
            Files.createDirectories(targetDir);
        } catch (IOException e) {
            throw new RuntimeException("创建目录失败: " + targetDir, e);
        }

        Path targetPath = targetDir.resolve(newFilename);
        try {
            Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);
            log.info("文件上传成功: {}", targetPath);
        } catch (IOException e) {
            throw new RuntimeException("文件保存失败: " + newFilename, e);
        }

        String relativePath = properties.getAccessPath() + "/" + directory + "/" + datePath + "/" + newFilename;
        return relativePath;
    }

    @Override
    public String uploadFile(MultipartFile file) {
        return uploadFile(file, "common");
    }

    @Override
    public String uploadFile(byte[] bytes, String fileName, String directory) {
        if (bytes == null || bytes.length == 0) {
            throw new BusinessException("上传文件内容不能为空");
        }

        if (bytes.length > properties.getMaxSize()) {
            throw new BusinessException("文件大小超过限制，最大允许: " + (properties.getMaxSize() / 1024 / 1024) + "MB");
        }

        String extension = getFileExtension(fileName);
        if (!isAllowedExtension(extension)) {
            throw new BusinessException("不支持的文件类型: " + extension);
        }

        String newFilename = generateFileName(fileName);
        String datePath = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        
        Path targetDir = rootLocation.resolve(directory).resolve(datePath);
        try {
            Files.createDirectories(targetDir);
        } catch (IOException e) {
            throw new RuntimeException("创建目录失败: " + targetDir, e);
        }

        Path targetPath = targetDir.resolve(newFilename);
        try {
            Files.write(targetPath, bytes);
            log.info("文件上传成功: {}", targetPath);
        } catch (IOException e) {
            throw new RuntimeException("文件保存失败: " + newFilename, e);
        }

        String relativePath = properties.getAccessPath() + "/" + directory + "/" + datePath + "/" + newFilename;
        return relativePath;
    }

    @Override
    public void deleteFile(String fileUrl) {
        if (fileUrl == null || fileUrl.isEmpty()) {
            return;
        }

        if (fileUrl.startsWith("http://") || fileUrl.startsWith("https://") || fileUrl.startsWith("blob:")) {
            log.warn("不支持删除远程URL文件: {}", fileUrl);
            return;
        }

        String relativePath = fileUrl;
        if (fileUrl.startsWith(properties.getAccessPath())) {
            relativePath = fileUrl.substring(properties.getAccessPath().length());
        }

        if (relativePath.startsWith("/")) {
            relativePath = relativePath.substring(1);
        }

        Path filePath = rootLocation.resolve(relativePath).normalize();
        
        if (!filePath.startsWith(rootLocation)) {
            log.warn("非法文件路径: {}", filePath);
            return;
        }

        try {
            Files.deleteIfExists(filePath);
            log.info("文件删除成功: {}", filePath);
        } catch (IOException e) {
            log.error("文件删除失败: {}", filePath, e);
        }
    }

    @Override
    public String getFileExtension(String filename) {
        if (filename == null || filename.isEmpty()) {
            return "";
        }
        int lastDotIndex = filename.lastIndexOf('.');
        if (lastDotIndex == -1) {
            return "";
        }
        return filename.substring(lastDotIndex + 1).toLowerCase();
    }

    @Override
    public boolean isAllowedExtension(String extension) {
        if (extension == null || extension.isEmpty()) {
            return false;
        }
        return Arrays.asList(properties.getAllowedExtensions()).contains(extension.toLowerCase());
    }

    @Override
    public String generateFileName(String originalFilename) {
        String extension = getFileExtension(originalFilename);
        String uuid = UUID.randomUUID().toString().replace("-", "");
        return uuid + (extension.isEmpty() ? "" : "." + extension);
    }
}
