package com.easyfarm.service;

import org.springframework.web.multipart.MultipartFile;

public interface IFileStorageService {

    String uploadFile(MultipartFile file, String directory);

    String uploadFile(MultipartFile file);

    String uploadFile(byte[] bytes, String fileName, String directory);

    void deleteFile(String fileUrl);

    String getFileExtension(String filename);

    boolean isAllowedExtension(String extension);

    String generateFileName(String originalFilename);
}
