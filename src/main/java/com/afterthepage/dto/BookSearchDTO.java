package com.afterthepage.dto;

import lombok.Data;

@Data
public class BookSearchDTO {

    private String keyword;
    private String searchType;
    private Long tagId;
    private String sortType;
    private int page;
    private int pageSize;

    private String readingStatus;

}
