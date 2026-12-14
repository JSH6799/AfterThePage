package com.afterthepage.dto;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class ReadingRecordDTO {

    private Long recordId;
    private Long readingId;
    private String content;
    private Integer pageNumber;
    private String visibility;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // 첨부 사진 등록
    private List<ReadingRecordImageDTO> images;

    private LocalDate recordDate;

}
