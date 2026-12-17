package com.afterthepage.dto;

import lombok.Data;

import java.util.List;

@Data
public class AdminBookEditDTO {

    private Long bookId;
    private String title;
    private String originalTitle;

    // 저자명 목록
    private List<String> authorNames;

    // 연결할 태그 ID 목록
    private List<Long> tagIds;

    // 수정할 판본 목록
    private List<AdminBookEditionEditDTO> editions;

    // 삭제할 판본 ID 목록
    private List<Long> deletedEditionIds;
}