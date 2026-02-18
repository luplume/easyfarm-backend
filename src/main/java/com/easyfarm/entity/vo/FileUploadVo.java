package com.easyfarm.entity.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

@Data
@Schema(description = "文件上传结果VO")
public class FileUploadVo implements Serializable {
    private static final long serialVersionUID = 1L;

    @Schema(description = "文件访问URL")
    private String url;

    @Schema(description = "原始文件名")
    private String filename;

    @Schema(description = "文件大小(字节)")
    private Long size;
}
