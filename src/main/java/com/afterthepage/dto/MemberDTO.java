package com.afterthepage.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class MemberDTO {

    private Long memberId;
    private String userId;
    private String password;
    private String nickname;
    private String email;
    private String profileImage;
    private String role;
    private Boolean enabled;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

}
