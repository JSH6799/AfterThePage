package com.afterthepage.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class NoticeDTO {

    private Long noticeId;
    private Long adminId;

    private String title;
    private String content;

    private Boolean enabled;
    private Boolean isPinned;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // 관리자 이름 표시용
    private String adminNickname;
}
