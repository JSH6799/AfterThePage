package com.afterthepage.dto;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class ReadingSessionDTO {

    // 독서 세션 정보
    private Long readingId;
    private Long memberId;
    private Long editionId;
    private String status;
    private LocalDate startedAt;
    private LocalDate endedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // 도서 정보
    private Long bookId;
    private String title;
    private String coverImage;
    private List<AuthorDTO> authors;

}
