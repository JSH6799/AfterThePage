package com.afterthepage.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ReadingRecordImageDTO {

    private Long recordImageId;
    private Long recordId;
    private String imagePath;
    private String originalName;
    private Integer sortOrder;
    private LocalDateTime createdAt;

}
