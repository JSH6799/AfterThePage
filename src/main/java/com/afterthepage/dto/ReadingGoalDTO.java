package com.afterthepage.dto;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class ReadingGoalDTO {

    private Long goalId;
    private Long memberId;
    private String goalType;
    private LocalDate periodStart;
    private Integer targetCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

}
