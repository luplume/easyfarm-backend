package com.easyfarm.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "file.storage")
public class FileStorageProperties {

    private String uploadPath = "../uploads";

    private String accessPath = "/uploads";

    private Long maxSize = 10 * 1024 * 1024L;

    private String[] allowedExtensions = {"jpg", "jpeg", "png", "gif", "webp", "bmp", "pdf", "doc", "docx", "xls", "xlsx"};
}
