package com.afterthepage.dto;

import lombok.Data;

@Data
public class LibrarySearchDTO {

    private String keyword;
    private String searchType;
    private String readingStatus;
    private String sortType;

}
