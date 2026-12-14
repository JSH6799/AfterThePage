package com.afterthepage.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AuthorDTO {

    private Long authorId;
    private String authorName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

}
