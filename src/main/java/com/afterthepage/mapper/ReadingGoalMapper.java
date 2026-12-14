package com.afterthepage.mapper;

import com.afterthepage.dto.ReadingGoalDTO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface ReadingGoalMapper {

    // 현재 연도 및 월의 독서 목표 조회
    List<ReadingGoalDTO> findCurrentGoals(@Param("memberId") Long memberId,
                                          @Param("yearStart") LocalDate yearStart,
                                          @Param("monthStart") LocalDate monthStart);

    // 연간 및 월간 완독 도서 수 조회
    int countCompletedBooks(
            @Param("memberId") Long memberId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    // 연간 및 월간 목표 설정
    int upsertGoal(@Param("memberId") Long memberId, @Param("goalType") String goalType,
                   @Param("periodStart") LocalDate periodStart, @Param("targetCount") int targetCount);

}
