package com.fashionstore.product;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Map;
import java.util.UUID;

@Service
public class ProductImageStorageService {

    private static final String CLOUDINARY = "cloudinary";

    private final Path uploadPath;
    private final String storageProvider;
    private final String cloudinaryFolder;
    private final Cloudinary cloudinary;

    public ProductImageStorageService(
            @Value("${app.upload.dir:uploads}") String uploadDir,
            @Value("${app.storage.provider:local}") String storageProvider,
            @Value("${app.storage.cloudinary-url:}") String cloudinaryUrl,
            @Value("${app.storage.cloudinary-folder:fashionstore/products}") String cloudinaryFolder
    ) {
        this.uploadPath = Paths.get(uploadDir).toAbsolutePath().normalize();
        this.storageProvider = storageProvider == null ? "local" : storageProvider.trim().toLowerCase();
        this.cloudinaryFolder = cloudinaryFolder;
        this.cloudinary = CLOUDINARY.equals(this.storageProvider) && StringUtils.hasText(cloudinaryUrl)
                ? new Cloudinary(cloudinaryUrl)
                : null;
    }

    public String store(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return null;
        }

        if (CLOUDINARY.equals(storageProvider)) {
            return storeInCloudinary(file);
        }

        return storeLocally(file);
    }

    private String storeInCloudinary(MultipartFile file) {
        if (cloudinary == null) {
            throw new IllegalStateException("Cloudinary storage is enabled but app.storage.cloudinary-url is not configured");
        }

        try {
            Map<?, ?> uploadResult = cloudinary.uploader().upload(
                    file.getBytes(),
                    ObjectUtils.asMap(
                            "folder", cloudinaryFolder,
                            "resource_type", "image",
                            "use_filename", true,
                            "unique_filename", true
                    )
            );
            Object secureUrl = uploadResult.get("secure_url");
            if (secureUrl == null) {
                throw new IllegalStateException("Cloudinary upload succeeded but did not return a secure URL");
            }
            return secureUrl.toString();
        } catch (IOException exception) {
            throw new UncheckedIOException("Failed to store product image in Cloudinary", exception);
        }
    }

    private String storeLocally(MultipartFile file) {
        try {
            Files.createDirectories(uploadPath);

            String originalFilename = StringUtils.cleanPath(file.getOriginalFilename());
            String extension = "";
            int dotIndex = originalFilename.lastIndexOf('.');
            if (dotIndex >= 0) {
                extension = originalFilename.substring(dotIndex);
            }

            String storedFileName = UUID.randomUUID() + extension;
            Path target = uploadPath.resolve(storedFileName);
            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
            return "/uploads/" + storedFileName;
        } catch (IOException exception) {
            throw new UncheckedIOException("Failed to store product image", exception);
        }
    }
}
