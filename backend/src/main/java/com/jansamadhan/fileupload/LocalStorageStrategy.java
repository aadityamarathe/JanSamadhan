package com.jansamadhan.fileupload;

import com.jansamadhan.exception.FileUploadException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import net.coobird.thumbnailator.Thumbnails;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Component
@Profile({"local", "dev"})
public class LocalStorageStrategy implements StorageStrategy {

    @Value("${app.file.upload-dir:./uploads}")
    private String uploadDir;

    @Override
    public String store(MultipartFile file, String subDirectory) {
        try {
            Path uploadPath = Paths.get(uploadDir, subDirectory);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            String originalFilename = file.getOriginalFilename();
            String extension = originalFilename != null && originalFilename.contains(".") 
                ? originalFilename.substring(originalFilename.lastIndexOf(".")) 
                : "";
            
            String newFilename = UUID.randomUUID().toString() + extension;
            Path filePath = uploadPath.resolve(newFilename);

            if (file.getContentType() != null && file.getContentType().startsWith("image/")) {
                Thumbnails.of(file.getInputStream())
                        .size(1024, 1024)
                        .outputQuality(0.8)
                        .toFile(filePath.toFile());
            } else {
                file.transferTo(filePath.toFile());
            }

            return Paths.get(subDirectory, newFilename).toString().replace("\\", "/");
        } catch (IOException e) {
            throw new FileUploadException("Failed to store file", e);
        }
    }

    @Override
    public void delete(String filePath) {
        try {
            Path fileToDeletePath = Paths.get(uploadDir, filePath);
            Files.deleteIfExists(fileToDeletePath);
        } catch (IOException e) {
            throw new FileUploadException("Failed to delete file", e);
        }
    }
}
