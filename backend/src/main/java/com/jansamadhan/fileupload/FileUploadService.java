package com.jansamadhan.fileupload;

import com.jansamadhan.exception.FileUploadException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;
import java.util.Arrays;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FileUploadService {

    private final StorageStrategy storageStrategy;

    @Value("${app.file.max-file-size:5242880}")
    private long maxFileSize;

    @Value("${app.file.allowed-types:image/jpeg,image/png,image/webp,application/pdf}")
    private String allowedTypesConfig;

    public String uploadFile(MultipartFile file) {
        validateFile(file);
        // Using a random sub-directory per upload batch or generic
        return storageStrategy.store(file, "general/" + UUID.randomUUID().toString());
    }
    
    public String uploadFileForComplaint(MultipartFile file, String trackingCode) {
        validateFile(file);
        return storageStrategy.store(file, "complaints/" + trackingCode);
    }

    public List<String> uploadMultipleFiles(List<MultipartFile> files, String subDirectory) {
        List<String> filePaths = new ArrayList<>();
        if (files == null || files.isEmpty()) return filePaths;

        for (MultipartFile file : files) {
            validateFile(file);
            filePaths.add(storageStrategy.store(file, subDirectory));
        }
        return filePaths;
    }

    public void validateFile(MultipartFile file) {
        if (file.isEmpty()) {
            throw new FileUploadException("File is empty");
        }
        if (file.getSize() > maxFileSize) {
            throw new FileUploadException("File size exceeds limit of " + maxFileSize + " bytes");
        }
        String contentType = file.getContentType();
        List<String> allowedTypes = Arrays.asList(allowedTypesConfig.split(","));
        if (contentType == null || !allowedTypes.contains(contentType)) {
            throw new FileUploadException("File type not allowed: " + contentType);
        }
    }
}
