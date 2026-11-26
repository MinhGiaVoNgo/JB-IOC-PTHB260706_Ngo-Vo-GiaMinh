package com.building.service.impl;

import com.building.exception.BadRequestException;
import com.building.service.FileStorageService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Set;
import java.util.UUID;

@Service
public class FileStorageServiceImpl implements FileStorageService {

    private static final String PUBLIC_PREFIX = "/uploads/";
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of(".jpg", ".jpeg", ".png", ".webp", ".gif");

    private final Path uploadLocation;

    public FileStorageServiceImpl(@Value("${app.upload.dir:uploads}") String uploadDir) {
        this.uploadLocation = Paths.get(uploadDir).toAbsolutePath().normalize();
        try {
            Files.createDirectories(this.uploadLocation);
        } catch (IOException ex) {
            throw new RuntimeException("Không thể tạo thư mục lưu ảnh upload", ex);
        }
    }

    @Override
    public String storeImage(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Tệp hình ảnh không được rỗng");
        }

        String rawName = file.getOriginalFilename() != null ? file.getOriginalFilename() : "design.png";
        String cleanName = Paths.get(StringUtils.cleanPath(rawName)).getFileName().toString();
        String lowerName = cleanName.toLowerCase();
        String contentType = file.getContentType();

        boolean validMime = contentType != null && contentType.toLowerCase().startsWith("image/");
        boolean validExt = ALLOWED_EXTENSIONS.stream().anyMatch(lowerName::endsWith);
        if (!validMime && !validExt) {
            throw new BadRequestException("Chỉ chấp nhận tệp hình ảnh (JPG, JPEG, PNG, WEBP, GIF)");
        }

        String safeFileName = UUID.randomUUID() + "_" + cleanName.replaceAll("\\s+", "_");

        try {
            Path targetPath = this.uploadLocation.resolve(safeFileName).normalize();
            Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);
            return PUBLIC_PREFIX + safeFileName;
        } catch (IOException ex) {
            throw new RuntimeException("Lỗi khi lưu tệp hình ảnh: " + safeFileName, ex);
        }
    }

    @Override
    public void deleteIfLocalUpload(String filePath) {
        if (filePath == null || !filePath.startsWith(PUBLIC_PREFIX)) {
            return;
        }
        String fileName = filePath.substring(PUBLIC_PREFIX.length());
        if (fileName.isBlank() || fileName.contains("..")) {
            return;
        }
        try {
            Path target = this.uploadLocation.resolve(fileName).normalize();
            if (target.startsWith(this.uploadLocation)) {
                Files.deleteIfExists(target);
            }
        } catch (IOException ignored) {
            // Bỏ qua lỗi xóa tệp cũ để không làm gián đoạn giao dịch cập nhật
        }
    }
}
