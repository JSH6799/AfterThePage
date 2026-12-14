
package com.afterthepage.service;

import com.afterthepage.dto.ReadingRecordDTO;
import com.afterthepage.dto.ReadingRecordImageDTO;
import com.afterthepage.mapper.ReadingRecordMapper;
import com.afterthepage.mapper.ReadingRecordImageMapper;
import com.afterthepage.mapper.ReadingSessionMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReadingRecordService {

    private final ReadingRecordMapper readingRecordMapper;
    private final ReadingRecordImageMapper readingRecordImageMapper;
    private final ReadingSessionMapper readingSessionMapper;
    private final FileStorageService fileStorageService;

    // 독서 세션의 기록 목록 조회
    @Transactional(readOnly = true)
    public List<ReadingRecordDTO> findByReadingId(Long readingId, Long memberId) {
        if (!isMyReadingSession(readingId, memberId)) {
            return List.of();
        }
        List<ReadingRecordDTO> records = readingRecordMapper.findByReadingId(readingId);
        for (ReadingRecordDTO record : records) {
            List<ReadingRecordImageDTO> images = readingRecordImageMapper.findByRecordId(record.getRecordId());
            record.setImages(images);
        }
        return records;
    }

    // 독서 기록 상세 조회
    @Transactional(readOnly = true)
    public ReadingRecordDTO findByRecordId(Long recordId, Long memberId) {
        ReadingRecordDTO record = readingRecordMapper.findByRecordId(recordId);
        if (record == null || !isMyReadingSession(record.getReadingId(), memberId)) {
            return null;
        }
        List<ReadingRecordImageDTO> images = readingRecordImageMapper.findByRecordId(recordId);
        record.setImages(images);
        return record;
    }

    // 독서 기록 등록
    @Transactional
    public int insertReadingRecord(ReadingRecordDTO readingRecord, Long memberId, List<MultipartFile> files) {
        Long readingId = readingRecord.getReadingId();
        // 회원의 독서 세션인지 확인
        if (!isMyReadingSession(readingId, memberId)) {
            return 0;
        }
        // 공개 범위 확인
        if (!isValidVisibility(readingRecord.getVisibility())) {
            throw new IllegalArgumentException("올바르지 않은 공개 범위입니다.");
        }
        // 독서 기록 저장
        int result = readingRecordMapper.insertReadingRecord(readingRecord);
        if (result == 0) {
            return 0;
        }
        // 첨부 이미지 저장
        saveRecordImages(readingRecord.getRecordId(), files, 1);
        return result;
    }

    // 독서 기록 수정
    @Transactional
    public int updateReadingRecord(ReadingRecordDTO readingRecord, Long memberId, List<Long> deleteImageIds,List<MultipartFile> newFiles) {
        // 기존 독서 기록 조회
        ReadingRecordDTO savedRecord = readingRecordMapper.findByRecordId(readingRecord.getRecordId());
        if (savedRecord == null || !isMyReadingSession(savedRecord.getReadingId(), memberId)) {
            return 0;
        }
        // 공개 범위 확인
        if (!isValidVisibility(readingRecord.getVisibility())) {
            throw new IllegalArgumentException("올바르지 않은 공개 범위입니다.");
        }
        // 독서 기록 수정
        readingRecord.setReadingId(savedRecord.getReadingId());
        int result = readingRecordMapper.updateReadingRecord(readingRecord);
        if (result == 0) {
            return 0;
        }
        // 기존 이미지 삭제
        if (deleteImageIds != null) {
            for (Long imageId : deleteImageIds) {
                deleteReadingRecordImage(readingRecord.getRecordId(), imageId, memberId);
            }
        }
        // 새 이미지 추가
        List<ReadingRecordImageDTO> savedImages = readingRecordImageMapper.findByRecordId(readingRecord.getRecordId());
        int nextSortOrder = savedImages.stream().mapToInt(ReadingRecordImageDTO::getSortOrder).max().orElse(0) + 1;
        saveRecordImages(readingRecord.getRecordId(), newFiles, nextSortOrder);
        return result;
    }

    // 독서 기록 삭제
    @Transactional
    public int deleteReadingRecord(Long recordId, Long memberId) {
        // 독서 기록 조회
        ReadingRecordDTO record = readingRecordMapper.findByRecordId(recordId);
        if (record == null || !isMyReadingSession(record.getReadingId(), memberId)) {
            return 0;
        }
        // 실제 저장된 이미지 경로 조회
        List<ReadingRecordImageDTO> images = readingRecordImageMapper.findByRecordId(recordId);
        List<String> imagePaths = images.stream().map(ReadingRecordImageDTO::getImagePath).toList();
        // 독서 기록 삭제
        int result = readingRecordMapper.deleteReadingRecord(recordId);
        // DB 삭제가 완료된 후 실제 파일 삭제
        if (result > 0) {
            deleteFilesAfterCommit(imagePaths);
        }
        return result;
    }

    // 독서 기록에 첨부된 이미지 개별 삭제
    @Transactional
    public int deleteReadingRecordImage(Long recordId, Long recordImageId, Long memberId) {
        // 독서 기록 조회
        ReadingRecordDTO record = readingRecordMapper.findByRecordId(recordId);
        if (record == null || !isMyReadingSession(record.getReadingId(), memberId)) {
            return 0;
        }
        // 해당 기록에 속한 이미지인지 확인
        List<ReadingRecordImageDTO> images = readingRecordImageMapper.findByRecordId(recordId);
        ReadingRecordImageDTO targetImage = images.stream()
                .filter(image -> image.getRecordImageId().equals(recordImageId))
                .findFirst()
                .orElse(null);
        if (targetImage == null) {
            return 0;
        }
        // 이미지 정보 삭제
        int result = readingRecordImageMapper.deleteReadingRecordImage(recordImageId);
        // DB 삭제가 완료된 후 실제 파일 삭제
        if (result > 0) {
            deleteFilesAfterCommit(List.of(targetImage.getImagePath()));
        }
        return result;
    }

    // 독서 세션의 기록 전체 삭제
    @Transactional
    public int deleteByReadingId(Long readingId, Long memberId) {
        if (!isMyReadingSession(readingId, memberId)) {
            return 0;
        }
        // 해당 세션의 이미지 경로 조회
        List<ReadingRecordImageDTO> images = readingRecordImageMapper.findByReadingId(readingId);
        List<String> imagePaths = images.stream().map(ReadingRecordImageDTO::getImagePath).toList();
        // 해당 세션의 기록 삭제
        int result = readingRecordMapper.deleteByReadingId(readingId);
        // DB 삭제가 완료된 후 실제 파일 삭제
        if (result > 0) {
            deleteFilesAfterCommit(imagePaths);
        }
        return result;
    }

    // 독서 기록 이미지 저장
    private void saveRecordImages(Long recordId, List<MultipartFile> files, int startSortOrder) {
        if (files == null || files.isEmpty()) {
            return;
        }
        List<String> savedPaths = new ArrayList<>();
        // DB 트랜잭션이 롤백되면 실제 파일도 삭제
        deleteFilesOnRollback(savedPaths);
        int sortOrder = startSortOrder;
        for (MultipartFile file : files) {
            if (file == null || file.isEmpty()) {
                continue;
            }
            String imagePath = fileStorageService.saveImage(file, "members/reading");
            savedPaths.add(imagePath);
            ReadingRecordImageDTO image = new ReadingRecordImageDTO();
            image.setRecordId(recordId);
            image.setImagePath(imagePath);
            image.setOriginalName(file.getOriginalFilename());
            image.setSortOrder(sortOrder++);

            int result = readingRecordImageMapper.insertReadingRecordImage(image);
            if (result == 0) {
                throw new RuntimeException("이미지 정보 저장에 실패했습니다.");
            }
        }
    }
    // 회원의 독서 세션인지 확인
    private boolean isMyReadingSession(Long readingId, Long memberId) {
        return readingSessionMapper.findReadingSessionById(readingId, memberId) != null;
    }
    // 공개 범위 확인
    private boolean isValidVisibility(String visibility) {
        return "PUBLIC".equals(visibility) || "PRIVATE".equals(visibility);
    }
    // DB 트랜잭션 커밋 이후 실제 파일 삭제
    private void deleteFilesAfterCommit(List<String> filePaths) {
        if (filePaths == null || filePaths.isEmpty()) {
            return;
        }
        TransactionSynchronizationManager.registerSynchronization(
                new TransactionSynchronization() {
                    @Override
                    public void afterCommit() {
                        fileStorageService.deleteFiles(filePaths);
                    }
                }
        );
    }

    // DB 트랜잭션 롤백 시 저장했던 실제 파일 삭제
    private void deleteFilesOnRollback(List<String> filePaths) {
        TransactionSynchronizationManager.registerSynchronization(
                new TransactionSynchronization() {
                    @Override
                    public void afterCompletion(int status) {
                        if (status != STATUS_COMMITTED) {
                            fileStorageService.deleteFiles(filePaths);
                        }
                    }
                }
        );
    }
}
