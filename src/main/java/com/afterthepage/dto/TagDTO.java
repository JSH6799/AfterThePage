package com.afterthepage.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class TagDTO {

    private Long tagId;
    private String tagName;
    private String category;
    private Boolean enabled;

    // 태그 제안 관련
    private String proposalStatus;
    private Long proposedBy;
    private String rejectReason;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
