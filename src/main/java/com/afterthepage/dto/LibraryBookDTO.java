package com.afterthepage.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class LibraryBookDTO {

    private Long libraryId;
    private Long editionId;
    private Long bookId;

    private String title;
    private List<AuthorDTO> authors;
    private String publisher;
    private String coverImage;
    private String format;

    private List<TagDTO> tags;

    private LocalDateTime createdAt;

    private String readingStatus;
    private Long readingId;

}
