package com.afterthepage.mapper;

import com.afterthepage.dto.ReadingSessionDTO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface ReadingSessionMapper {

    // 회원별 독서 세션 목록 조회
    List<ReadingSessionDTO> findReadingSessionsByMemberId(@Param("memberId") Long memberId);

    // 독서 세션 상세 조회
    ReadingSessionDTO findReadingSessionById(@Param("readingId") Long readingId, @Param("memberId") Long memberId);

    // 독서 세션 생성
    int insertReadingSession(ReadingSessionDTO readingSession);

    // 동일 판본의 진행 중인 독서 세션 조회
    ReadingSessionDTO findActiveReadingSession(@Param("memberId") Long memberId, @Param("editionId") Long editionId);

    // 독서 완료 처리
    int completeReadingSession(@Param("readingId") Long readingId, @Param("memberId") Long memberId, @Param("endedAt")LocalDate endedAt);

    // 독서 중단 처리
    int stopReadingSession(@Param("readingId") Long readingId, @Param("memberId") Long memberId, @Param("endedAt") LocalDate endedAt);

    // 캘린더 월별 독서 기간 조회
    List<ReadingSessionDTO> findCalendarSessionsByMemberId(@Param("memberId") Long memberId,
                                                           @Param("startDate") LocalDate startDate,
                                                           @Param("endDate") LocalDate endDate);

}
