package com.afterthepage.dto;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
public class BookRequestDTO {

    private Long requestId;
    private Long memberId;

    private String title;
    private String originalTitle;

    // 신청 폼 입력용 저자 정보
    private List<Long> authorIds = new ArrayList<>();
    private List<String> newAuthorNames = new ArrayList<>();

    // 신청 폼 입력용 태그 정보
    private List<Long> tagIds = new ArrayList<>();

    private String isbn;
    private String publisher;
    private String translator;
    private LocalDate publishedAt;
    private String format;
    private String description;
    private String coverImage;

    // 기존 도서 등록 SQL 호환용
    private String storeName;
    private String bookType;
    private String purchaseUrl;

    private String status = "PENDING";
    private String rejectReason;

    private Long reviewedBy;
    private LocalDateTime createdAt;
    private LocalDateTime reviewedAt;

    private Long bookId;
    private Long editionId;

    // DB에서 조회한 신청 저자명
    private List<String> authorNames = new ArrayList<>();

    // DB에서 조회한 신청 태그명
    private List<String> tagNames = new ArrayList<>();

}
