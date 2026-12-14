package com.afterthepage.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ReadingQuoteDTO {

    private Long quoteId;
    private Long noteId;
    private String quoteContent;
    private String reflection;
    private Integer pageNumber;
    private Integer sortOrder;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

}
