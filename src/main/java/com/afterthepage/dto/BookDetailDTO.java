package com.afterthepage.dto;

import lombok.Data;

import java.util.List;

@Data
public class BookDetailDTO {

    private Long bookId;
    private String title;
    private String originalTitle;
    private List<AuthorDTO> authors;
    private List<BookEditionDTO> editions;
    private List<TagDTO> tags;
    private List<BookPurchaseLinkDTO> purchaseLinks;

}
