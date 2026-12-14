package com.afterthepage.mapper;

import com.afterthepage.dto.ReadingRecordDTO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface ReadingRecordMapper {

    // 독서 세션에 등록된 기록 목록 조회
    List<ReadingRecordDTO> findByReadingId(@Param("readingId") Long readingId);

    // 독서 기록 상세 조회
    ReadingRecordDTO findByRecordId(@Param("recordId") Long recordId);

    // 독서 기록 등록
    int insertReadingRecord(ReadingRecordDTO readingRecord);

    // 독서 기록 수정
    int updateReadingRecord(ReadingRecordDTO readingRecord);

    // 독서 기록 삭제
    int deleteReadingRecord(@Param("recordId") Long recordId);

    // 독서 세션의 기록 전체 삭제
    int deleteByReadingId(@Param("readingId") Long readingId);

    // 공개 독서 기록 목록 조회
    List<ReadingRecordDTO> findPublicRecordsByReadingId(@Param("readingId") Long readingId);

    // 캘린더 월별 독서 기록 조회
    List<ReadingRecordDTO> findCalendarRecordsByMemberId(@Param("memberId") Long memberId,
                                                         @Param("startDate") LocalDate startDate,
                                                         @Param("endDate") LocalDate endDate);

}
