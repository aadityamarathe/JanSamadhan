package com.jansamadhan.fileupload;

import org.springframework.web.multipart.MultipartFile;

public interface StorageStrategy {
    String store(MultipartFile file, String subDirectory);
    void delete(String filePath);
}
