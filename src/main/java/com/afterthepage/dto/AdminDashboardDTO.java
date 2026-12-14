package com.afterthepage.dto;

import lombok.Data;

@Data
public class AdminDashboardDTO {

    // 전체 회원 수
    private Long totalMemberCount;
    // 활성 회원 수
    private Long activeMemberCount;
    // 전체 도서 수
    private Long totalBookCount;
    // 전체 독서 기록 수
    private Long totalReadingCount;
    // 공개 독서 기록 수
    private Long publicRecordCount;

}
