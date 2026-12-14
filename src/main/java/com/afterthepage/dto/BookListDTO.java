package com.afterthepage.dto;

import lombok.Data;

import java.util.List;

@Data
public class BookListDTO {

    private Long bookId;
    private String title;
    private List<AuthorDTO> authors;
    private String publisher;
    private String coverImage;
    private List<TagDTO> tags;
    private int editionCount;

}
