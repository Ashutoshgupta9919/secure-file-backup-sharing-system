package com.securebackup.service;

import com.securebackup.dto.FileResponse;
import com.securebackup.entity.StoredFile;
import com.securebackup.entity.User;
import com.securebackup.repository.StoredFileRepository;
import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class FileService {

    private final StoredFileRepository storedFileRepository;
    private final Path uploadPath;
    private final Path backupPath;

    public FileService(
            StoredFileRepository storedFileRepository,
            @Value("${app.upload-dir}") String uploadDir,
            @Value("${app.backup-dir}") String backupDir) {
        this.storedFileRepository = storedFileRepository;
        this.uploadPath = Paths.get(uploadDir);
        this.backupPath = Paths.get(backupDir);
    }

    public FileResponse uploadFile(MultipartFile file, User user) {
        if (file == null || file.isEmpty()) {
            throw new RuntimeException("Please choose a file to upload");
        }

        try {
            Files.createDirectories(uploadPath);
            Files.createDirectories(backupPath);

            String originalName = getCleanFileName(file.getOriginalFilename());
            String savedName = UUID.randomUUID() + "_" + originalName;

            Path targetFile = uploadPath.resolve(savedName);
            Path backupFile = backupPath.resolve(savedName);

            Files.copy(file.getInputStream(), targetFile, StandardCopyOption.REPLACE_EXISTING);

            // Backup is just a second copy in another local folder.
            Files.copy(targetFile, backupFile, StandardCopyOption.REPLACE_EXISTING);

            StoredFile storedFile = new StoredFile(originalName, targetFile.toString(), user);
            StoredFile savedFile = storedFileRepository.save(storedFile);

            return new FileResponse(savedFile.getId(), savedFile.getFilename());
        } catch (IOException ex) {
            throw new RuntimeException("Upload failed. Please try again");
        }
    }

    public List<FileResponse> getFiles(User user) {
        return storedFileRepository.findByUserOrderByIdDesc(user)
                .stream()
                .map(file -> new FileResponse(file.getId(), file.getFilename()))
                .collect(Collectors.toList());
    }

    public Resource downloadFile(Long fileId, User user) {
        StoredFile storedFile = getFileOwnedByUser(fileId, user);

        try {
            Path filePath = Paths.get(storedFile.getFilepath());
            Resource resource = new UrlResource(filePath.toUri());

            if (!resource.exists()) {
                throw new RuntimeException("File not found on server");
            }

            return resource;
        } catch (MalformedURLException ex) {
            throw new RuntimeException("Could not read file");
        }
    }

    public String getDownloadFileName(Long fileId, User user) {
        StoredFile storedFile = getFileOwnedByUser(fileId, user);
        return storedFile.getFilename();
    }

    public void deleteFile(Long fileId, User user) {
        StoredFile storedFile = getFileOwnedByUser(fileId, user);

        try {
            Path filePath = Paths.get(storedFile.getFilepath());
            Files.deleteIfExists(filePath);

            String savedFileName = filePath.getFileName().toString();
            Files.deleteIfExists(backupPath.resolve(savedFileName));

            storedFileRepository.delete(storedFile);
        } catch (IOException ex) {
            throw new RuntimeException("Delete failed. Please try again");
        }
    }

    private StoredFile getFileOwnedByUser(Long fileId, User user) {
        return storedFileRepository.findByIdAndUser(fileId, user)
                .orElseThrow(() -> new RuntimeException("File not found"));
    }

    private String getCleanFileName(String filename) {
        if (filename == null || filename.trim().isEmpty()) {
            return "uploaded-file";
        }

        return Paths.get(filename)
                .getFileName()
                .toString()
                .replaceAll("[\\r\\n\"]", "_");
    }
}
