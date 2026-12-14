package com.afterthepage.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class InquiryDTO {

    // 문의 정보
    private Long inquiryId;
    private Long memberId;
    private String title;
    private String content;
    private String status;
    private Boolean enabled;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // 작성 회원 정보
    private String userId;
    private String nickname;
    private String email;

    // 관리자 답변 정보
    private Long replyId;
    private Long adminId;
    private String replyContent;
    private String adminNickname;
    private Boolean replyEnabled;
    private LocalDateTime replyCreatedAt;
    private LocalDateTime replyUpdatedAt;
}
