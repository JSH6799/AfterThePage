package com.afterthepage.dto;

import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class AdminBookEditionEditDTO {

    private Long editionId;

    private String isbn;
    private String publisher;
    private String translator;
    private LocalDate publishedAt;
    private String format;
    private String description;

    // 구매 링크 목록
    private List<AdminBookPurchaseLinkEditDTO> purchaseLinks;
}