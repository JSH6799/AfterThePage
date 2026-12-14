package com.afterthepage.dto;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class ReadingBookGroupDTO {

    // 도서 정보
    private Long bookId;
    private String title;
    private List<AuthorDTO> authors;

    // 해당 도서의 독서 기록 목록
    private List<ReadingSessionDTO> sessions = new ArrayList<>();

}
