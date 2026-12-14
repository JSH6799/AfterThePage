package com.afterthepage.dto;

import lombok.Data;

@Data
public class MyPageStatsDTO {

    // 읽은 책 수
    private int readBookCount;

    // 독서 기록 수(중간 기록 + 최종 감상)
    private int readingRecordCount;

    // 내 서재 도서 수
    private int libraryBookCount;

    // 공개 독서 기록 수
    private int publicRecordCount;

    // 받은 하트 반응 수
    private int heartReactionCount;

    // 받은 행복 반응 수
    private int happyReactionCount;

    // 받은 책 반응 수
    private int bookReactionCount;

}
