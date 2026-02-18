package com.easyfarm.entity.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

@Data
@Schema(description = "文件上传请求")
public class FileUploadReq {

    @Schema(description = "上传的文件")
    private MultipartFile file;

    @Schema(description = "存储目录", defaultValue = "common")
    private String directory = "common";
}
