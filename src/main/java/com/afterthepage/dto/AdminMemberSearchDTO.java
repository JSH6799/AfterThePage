package com.afterthepage.dto;

import lombok.Data;

@Data
public class AdminMemberSearchDTO {

    private String keyword;
    private String searchType = "userId";
    private String status = "ALL";

    private Integer page = 1;
    private Integer pageSize = 10;

    private Long totalCount = 0L;
    private Integer totalPages = 0;

    public int getOffset() {
        return (page - 1) * pageSize;
    }
}
