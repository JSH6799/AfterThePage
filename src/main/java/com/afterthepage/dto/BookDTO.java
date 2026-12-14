package com.afterthepage.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class BookDTO {

    private Long bookId;
    private String title;
    private String originalTitle;
    LocalDateTime createdAt;
    LocalDateTime updatedAt;

}
