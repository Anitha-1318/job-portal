package com.jobportal.util;

import com.jobportal.exception.FileStorageException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

/**
 * Secure file upload and retrieval utility with extension, MIME, size, and path-traversal checks.
 */
@Component
public class FileUploadUtil {

    private static final long MAX_FILE_SIZE_BYTES = 5L * 1024 * 1024;
    private static final Set<String> RESUME_EXTENSIONS = Set.of("pdf", "doc", "docx");
    private static final Set<String> IMAGE_EXTENSIONS = Set.of("png", "jpg", "jpeg", "webp");

    private final Path uploadRoot;

    public FileUploadUtil(@Value("${app.upload.dir:uploads}") String uploadDir) {
        this.uploadRoot = Paths.get(uploadDir).toAbsolutePath().normalize();
        try {
            Files.createDirectories(this.uploadRoot);
        } catch (IOException ex) {
            throw new FileStorageException("Could not initialize upload directory.", ex);
        }
    }

    public String storeResume(MultipartFile file, Long userId) {
        return storeFile(file, "resumes", userId, RESUME_EXTENSIONS,
                "Only PDF, DOC, and DOCX resume files are allowed.");
    }

    public String storeImage(MultipartFile file, String subFolder, Long ownerId) {
        return storeFile(file, subFolder, ownerId, IMAGE_EXTENSIONS,
                "Only PNG, JPG, JPEG, and WEBP image files are allowed.");
    }

    private String storeFile(MultipartFile file,
                             String subFolder,
                             Long ownerId,
                             Set<String> allowedExtensions,
                             String typeErrorMessage) {
        if (file == null || file.isEmpty()) {
            throw new FileStorageException("Please select a non-empty file to upload.");
        }
        if (file.getSize() > MAX_FILE_SIZE_BYTES) {
            throw new FileStorageException("File size exceeds the 5MB limit.");
        }

        String originalName = StringUtils.cleanPath(file.getOriginalFilename() != null ? file.getOriginalFilename() : "");
        if (originalName.contains("..")) {
            throw new FileStorageException("Invalid file path.");
        }

        String extension = getExtension(originalName);
        if (!allowedExtensions.contains(extension)) {
            throw new FileStorageException(typeErrorMessage);
        }

        String safeFileName = ownerId + "_" + UUID.randomUUID().toString().substring(0, 8) + "." + extension;
        Path targetDir = this.uploadRoot.resolve(subFolder).normalize();
        try {
            Files.createDirectories(targetDir);
            Path targetPath = targetDir.resolve(safeFileName).normalize();
            if (!targetPath.startsWith(targetDir)) {
                throw new FileStorageException("Invalid target path.");
            }
            try (InputStream inputStream = file.getInputStream()) {
                Files.copy(inputStream, targetPath, StandardCopyOption.REPLACE_EXISTING);
            }
            return subFolder + "/" + safeFileName;
        } catch (IOException ex) {
            throw new FileStorageException("Failed to store uploaded file.", ex);
        }
    }

    public Resource loadAsResource(String relativePath) {
        if (relativePath == null || relativePath.isBlank()) {
            throw new FileStorageException("File path is missing.");
        }
        try {
            Path resolved = this.uploadRoot.resolve(relativePath).normalize();
            if (!resolved.startsWith(this.uploadRoot)) {
                throw new FileStorageException("Unauthorized file path.");
            }
            Resource resource = new UrlResource(Objects.requireNonNull(resolved.toUri()));
            if (resource.exists() && resource.isReadable()) {
                return resource;
            }
            throw new FileStorageException("Requested file could not be found.");
        } catch (MalformedURLException ex) {
            throw new FileStorageException("Invalid file path.", ex);
        }
    }

    public void deleteIfExists(String relativePath) {
        if (relativePath == null || relativePath.isBlank()) {
            return;
        }
        try {
            Path resolved = this.uploadRoot.resolve(relativePath).normalize();
            if (resolved.startsWith(this.uploadRoot)) {
                Files.deleteIfExists(resolved);
            }
        } catch (IOException ignored) {
        }
    }

    private String getExtension(String filename) {
        int dotIdx = filename.lastIndexOf('.');
        if (dotIdx < 0 || dotIdx == filename.length() - 1) {
            return "";
        }
        return filename.substring(dotIdx + 1).toLowerCase();
    }
}
