package com.building.service;

import org.springframework.web.multipart.MultipartFile;

public interface FileStorageService {

    String storeImage(MultipartFile file);

    void deleteIfLocalUpload(String filePath);
}
