package com.afterthepage.dto;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class PublicReadingDTO {

    private Long readingId;
    private Long noteId;

    // 도서 정보
    private Long bookId;
    private String title;
    private String coverImage;

    // 작성자 정보
    private Long memberId;
    private String nickname;
    private String profileImage;

    // 독서 정보
    private String status;
    private LocalDate startedAt;
    private LocalDate endedAt;

    // 감상 정보
    private String content;
    private LocalDateTime createdAt;

    // 공감 수
    private Integer reactionCount;

}
