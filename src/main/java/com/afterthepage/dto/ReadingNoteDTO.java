package com.afterthepage.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ReadingNoteDTO {

    private Long noteId;
    private Long readingId;
    private String content;
    private String visibility;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

}
