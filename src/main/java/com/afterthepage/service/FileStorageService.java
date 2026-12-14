package com.afterthepage.service;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Locale;
import java.util.UUID;


@Service
public class FileStorageService {

    private final String uploadDir = "C:/afterThePage-uploads";

    public String saveImage(MultipartFile file, String folder) {
        if (file == null || file.isEmpty()) {
            return null;
        }

        // 파일 하나 당 크기 제한(10MB)
        if (file.getSize() > 10 * 1024 * 1024) {
            throw new IllegalArgumentException("이미지는 10MB 이하만 업로드 가능합니다.");
        }

        if (folder == null || folder.isBlank()) {
            throw new IllegalArgumentException("저장 폴더를 지정해주세요.");
        }

        try{
            String originalName = file.getOriginalFilename();

            if (originalName == null || !originalName.contains(".")) {
                throw new IllegalArgumentException("올바른 이미지 파일이 아닙니다.");
            }

            String extension = originalName.substring(originalName.lastIndexOf(".")+1).toLowerCase(Locale.ROOT);

            if (!List.of("jpg","jpeg","png","gif","bmp","webp").contains(extension)) {
                throw new IllegalArgumentException("이미지 파일만 업로드 가능합니다");
            }

            Path basePath = Paths.get(uploadDir).toAbsolutePath().normalize();
            Path path = basePath.resolve(folder).normalize();

            if (!path.startsWith(basePath)) {
                throw new IllegalArgumentException("잘못된 저장 경로입니다.");
            }

            Files.createDirectories(path);
            String saveName = UUID.randomUUID()+"."+extension;
            file.transferTo(path.resolve(saveName));

            return folder + "/" + saveName;
        }catch (IOException e) {
            throw new RuntimeException("이미지 저장 실패", e);
        }
    }


    // 파일 삭제
    public void deleteFile(String filePath) {
        if (filePath == null || filePath.isBlank()) {
            return;
        }
        try {
            Path basePath = Paths.get(uploadDir).toAbsolutePath().normalize();
            Path targetPath = basePath.resolve(filePath).normalize();

            // 업로드 폴더 외부의 파일 삭제 방지
            if (!targetPath.startsWith(basePath) || targetPath.equals(basePath)) {
                throw new IllegalArgumentException("잘못된 파일 경로입니다.");
            }

            Files.deleteIfExists(targetPath);

        }catch (IOException e) {
            throw new RuntimeException("파일 삭제 실패", e);
        }
    }

    // 여러 파일 삭제
    public void deleteFiles(List<String> filePaths) {
        if (filePaths == null || filePaths.isEmpty()) {
            return;
        }
        for (String filePath : filePaths) {
            deleteFile(filePath);
        }
    }
}
