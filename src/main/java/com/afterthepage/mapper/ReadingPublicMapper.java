package com.afterthepage.mapper;

import com.afterthepage.dto.PublicReadingDTO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ReadingPublicMapper {

    // 공개 독서 기록 목록 조회
    List<PublicReadingDTO> findPublicReadings(@Param("keyword") String keyword,
                                              @Param("offset") int offset,
                                              @Param("pageSize") int pageSize);

    // 공개 독서 기록 전체 개수
    int countPublicReadings(@Param("keyword") String keyword);

    // 공개 독서 기록 상세 조회
    PublicReadingDTO findPublicReadingDetail(@Param("readingId") Long readingId);

    // 메인 최근 공개 독서 기록 조회
    List<PublicReadingDTO> findRecentPublicRecords(@Param("limit") int limit);

}
