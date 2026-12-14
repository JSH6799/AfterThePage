package com.afterthepage.dto;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class BookEditionDTO {

    private Long editionId;
    private Long bookId;
    private String isbn;
    private String publisher;
    private String translator;
    private LocalDate publishedAt;
    private String format;
    private String description;
    private String coverImage;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private List<BookPurchaseLinkDTO> purchaseLinks;

}
