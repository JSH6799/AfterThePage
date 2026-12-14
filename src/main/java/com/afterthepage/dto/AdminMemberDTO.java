package com.afterthepage.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AdminMemberDTO {

    private Long memberId;
    private String userId;
    private String nickname;
    private String email;
    private String profileImage;
    private String role;
    private Boolean enabled;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // 회원 활동 통계
    private int readingCount;
    private int recordCount;
    private int bookRequestCount;
    private int inquiryCount;
}
