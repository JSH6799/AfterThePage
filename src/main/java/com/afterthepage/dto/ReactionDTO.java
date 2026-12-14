package com.afterthepage.dto;

import lombok.Data;

@Data
public class ReactionDTO {

    private Long reactionId;
    private Long memberId;
    private Long noteId;
    private Long recordId;
    private String emojiCode;
    private Integer reactionCount;

}
