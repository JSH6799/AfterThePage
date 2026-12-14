package com.afterthepage.mapper;

import com.afterthepage.dto.ReadingRecordImageDTO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ReadingRecordImageMapper {

    // 독서 기록에 첨부된 이미지 목록 조회
    List<ReadingRecordImageDTO> findByRecordId(@Param("recordId") Long recordId);

    // 독서 기록의 이미지 전체 조회
    List<ReadingRecordImageDTO> findByReadingId(@Param("readingId") Long readingId);

    // 이미지 정보 등록
    int insertReadingRecordImage(ReadingRecordImageDTO image);

    // 이미지 정보 삭제
    int deleteReadingRecordImage(@Param("recordImageId") Long recordImageId);

    // 독서 기록에 첨부된 이미지 정보 전체 삭제
    int deleteByRecordId(@Param("recordId") Long recordId);

    // 공개 독서 기록에 첨부된 이미지 목록 조회
    List<ReadingRecordImageDTO> findPublicImagesByReadingId(@Param("readingId") Long readingId);

}
