package com.afterthepage.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class BookPurchaseLinkDTO {

    private Long purchaseLinkId;
    private Long editionId;
    private String storeName;
    private String bookType;
    private String purchaseUrl;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

}
